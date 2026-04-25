package com.campus.market.service;

import com.campus.market.entity.ExchangeOrder;
import com.campus.market.entity.Post;
import com.campus.market.entity.Prize;
import com.campus.market.entity.User;
import com.campus.market.repository.ExchangeOrderRepository;
import com.campus.market.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExchangeOrderService {

    @Autowired
    private ExchangeOrderRepository exchangeOrderRepository;

    @Autowired
    private PrizeService prizeService;

    @Autowired
    private PointsService pointsService;

    @Autowired
    private PostRepository postRepository;

    public List<ExchangeOrder> getOrdersByUser(User user) {
        return exchangeOrderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Page<ExchangeOrder> getOrdersByUser(User user, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return exchangeOrderRepository.findByUserOrderByCreatedAtDesc(user, pageable);
    }

    public List<ExchangeOrder> getAllOrders() {
        return exchangeOrderRepository.findAllByOrderByCreatedAtDesc();
    }

    public Page<ExchangeOrder> getAllOrders(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return exchangeOrderRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public List<ExchangeOrder> getOrdersByStatus(String status) {
        return exchangeOrderRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public Page<ExchangeOrder> getOrdersByStatus(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return exchangeOrderRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }

    public ExchangeOrder getById(Long id) {
        return exchangeOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
    }

    @Transactional
    public ExchangeOrder createOrder(User user, Prize prize, Long relatedPostId) {
        if (user.getPoints() < prize.getPoints()) {
            throw new RuntimeException("积分不足");
        }

        if (!prize.getIsActive()) {
            throw new RuntimeException("该奖品已下架");
        }

        if (prize.getStock() != null && prize.getStock() <= 0) {
            throw new RuntimeException("奖品库存不足");
        }

        if ("PIN".equals(prize.getType()) && relatedPostId == null) {
            throw new RuntimeException("置顶奖品需要指定帖子ID");
        }

        if ("PIN".equals(prize.getType())) {
            Post post = postRepository.findById(relatedPostId)
                    .orElseThrow(() -> new RuntimeException("帖子不存在"));
            if (!post.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("只能置顶自己的帖子");
            }
        }

        pointsService.deductPoints(user, prize.getPoints(), "EXCHANGE", "兑换" + prize.getName(), prize.getId());

        prizeService.decreaseStock(prize.getId());

        ExchangeOrder order = new ExchangeOrder();
        order.setUser(user);
        order.setPrize(prize);
        order.setPoints(prize.getPoints());
        order.setStatus("PIN".equals(prize.getType()) ? "COMPLETED" : "PENDING");
        order.setRelatedPostId(relatedPostId);

        ExchangeOrder savedOrder = exchangeOrderRepository.save(order);

        if ("PIN".equals(prize.getType())) {
            pinPost(relatedPostId, prize.getPinDays() != null ? prize.getPinDays() : 7);
        }

        return savedOrder;
    }

    @Transactional
    public void pinPost(Long postId, int days) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("帖子不存在"));
        
        post.setIsPinned(true);
        post.setPinnedUntil(LocalDateTime.now().plusDays(days));
        post.setPinPriority(post.getPinPriority() + 1);
        
        postRepository.save(post);
    }

    @Transactional
    public ExchangeOrder processOrder(Long orderId, boolean approved, User admin, String remark) {
        ExchangeOrder order = getById(orderId);
        
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("该订单已处理");
        }

        order.setStatus(approved ? "COMPLETED" : "REJECTED");
        order.setProcessedBy(admin);
        order.setProcessedAt(LocalDateTime.now());
        order.setRemark(remark);

        if (!approved) {
            pointsService.addPoints(
                order.getUser(), 
                order.getPoints(), 
                "REFUND", 
                "订单取消，积分返还", 
                orderId
            );
        }

        return exchangeOrderRepository.save(order);
    }
}
