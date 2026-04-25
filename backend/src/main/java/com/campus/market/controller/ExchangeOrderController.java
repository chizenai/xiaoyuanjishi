package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.PageResponse;
import com.campus.market.entity.ExchangeOrder;
import com.campus.market.entity.Prize;
import com.campus.market.entity.User;
import com.campus.market.service.AuthService;
import com.campus.market.service.ExchangeOrderService;
import com.campus.market.service.PrizeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/exchange-orders")
public class ExchangeOrderController {

    @Autowired
    private ExchangeOrderService exchangeOrderService;

    @Autowired
    private PrizeService prizeService;

    @Autowired
    private AuthService authService;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("请先登录");
        }
        String username = authentication.getName();
        return authService.getByUsername(username);
    }

    @GetMapping
    public ApiResponse<PageResponse<ExchangeOrder>> getMyOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            User user = getCurrentUser();
            Page<ExchangeOrder> ordersPage = exchangeOrderService.getOrdersByUser(user, page, size);
            return ApiResponse.success(PageResponse.fromPage(ordersPage));
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping("/exchange")
    public ApiResponse<ExchangeOrder> exchangePrize(@RequestBody Map<String, Object> request) {
        try {
            User user = getCurrentUser();
            
            Long prizeId = ((Number) request.get("prizeId")).longValue();
            Long relatedPostId = request.get("relatedPostId") != null 
                ? ((Number) request.get("relatedPostId")).longValue() 
                : null;

            Optional<Prize> prizeOpt = prizeService.getById(prizeId);
            if (!prizeOpt.isPresent()) {
                return ApiResponse.error("奖品不存在");
            }

            ExchangeOrder order = exchangeOrderService.createOrder(user, prizeOpt.get(), relatedPostId);
            return ApiResponse.success("兑换成功", order);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<ExchangeOrder> getOrderById(@PathVariable Long id) {
        try {
            User user = getCurrentUser();
            ExchangeOrder order = exchangeOrderService.getById(id);
            
            if (!order.getUser().getId().equals(user.getId())) {
                return ApiResponse.error("无权查看此订单");
            }
            
            return ApiResponse.success(order);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
