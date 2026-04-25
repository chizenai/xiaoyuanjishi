package com.campus.market.service;

import com.campus.market.dto.CreateLostFoundRequest;
import com.campus.market.entity.LostFound;
import com.campus.market.entity.Notification;
import com.campus.market.entity.User;
import com.campus.market.repository.LostFoundRepository;
import com.campus.market.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LostFoundService {

    @Autowired
    private LostFoundRepository lostFoundRepository;

    @Autowired
    private PointsService pointsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    public List<LostFound> getAllLostFound() {
        return lostFoundRepository.findByStatusAndVerifyStatusOrderByCreatedAtDesc("active", "APPROVED");
    }

    public Page<LostFound> getAllLostFound(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return lostFoundRepository.findByStatusAndVerifyStatusOrderByCreatedAtDesc("active", "APPROVED", pageable);
    }

    public List<LostFound> getLostFoundByType(String type) {
        return lostFoundRepository.findByTypeAndStatusAndVerifyStatusOrderByCreatedAtDesc(type, "active", "APPROVED");
    }

    public Page<LostFound> getLostFoundByType(String type, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return lostFoundRepository.findByTypeAndStatusAndVerifyStatusOrderByCreatedAtDesc(type, "active", "APPROVED", pageable);
    }

    public List<LostFound> searchLostFound(String keyword) {
        return lostFoundRepository.searchLostFoundWithVerifyStatus(keyword, "active", "APPROVED");
    }

    public Page<LostFound> searchLostFound(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return lostFoundRepository.searchLostFoundWithVerifyStatus(keyword, "active", "APPROVED", pageable);
    }

    public Optional<LostFound> getLostFoundById(Long id) {
        return lostFoundRepository.findById(id);
    }

    public List<LostFound> getLostFoundByUserId(Long userId) {
        return lostFoundRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Page<LostFound> getLostFoundByUserId(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return lostFoundRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public List<LostFound> getAllForAdmin() {
        return lostFoundRepository.findAllByOrderByCreatedAtDesc();
    }

    public Page<LostFound> getAllForAdmin(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return lostFoundRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    public List<LostFound> getByVerifyStatus(String verifyStatus) {
        return lostFoundRepository.findByVerifyStatusOrderByCreatedAtDesc(verifyStatus);
    }

    public Page<LostFound> getByVerifyStatus(String verifyStatus, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return lostFoundRepository.findByVerifyStatusOrderByCreatedAtDesc(verifyStatus, pageable);
    }

    @Transactional
    public LostFound createLostFound(CreateLostFoundRequest request, User user) {
        LostFound lostFound = new LostFound();
        lostFound.setTitle(request.getTitle());
        lostFound.setDescription(request.getDescription());
        lostFound.setType(request.getType());
        lostFound.setImages(request.getImages());
        lostFound.setContact(request.getContact());
        lostFound.setLocation(request.getLocation());
        lostFound.setStatus("active");
        lostFound.setVerifyStatus("PENDING");
        lostFound.setUser(user);

        LostFound saved = lostFoundRepository.save(lostFound);

        sendNotificationToAdmins(saved, user, "LOSTFOUND_NEW");

        return saved;
    }

    @Transactional
    public LostFound updateLostFound(Long id, CreateLostFoundRequest request, User user) {
        LostFound lostFound = lostFoundRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        if (!lostFound.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权编辑此记录");
        }

        lostFound.setTitle(request.getTitle());
        lostFound.setDescription(request.getDescription());
        lostFound.setType(request.getType());
        lostFound.setImages(request.getImages());
        lostFound.setContact(request.getContact());
        lostFound.setLocation(request.getLocation());

        return lostFoundRepository.save(lostFound);
    }

    @Transactional
    public void deleteLostFound(Long id, User user) {
        LostFound lostFound = lostFoundRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        if (!lostFound.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权删除此记录");
        }

        lostFound.setStatus("deleted");
        lostFoundRepository.save(lostFound);
    }

    @Transactional
    public LostFound markAsFound(Long id, User user) {
        LostFound lostFound = lostFoundRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        if (!lostFound.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("无权操作此记录");
        }

        if ("pending_found".equals(lostFound.getStatus())) {
            throw new RuntimeException("已提交找到申请，等待管理员审核");
        }

        if ("found".equals(lostFound.getStatus())) {
            throw new RuntimeException("该物品已标记为找到");
        }

        lostFound.setStatus("pending_found");
        LostFound saved = lostFoundRepository.save(lostFound);

        sendNotificationToAdmins(saved, user, "LOSTFOUND_FOUND");

        return saved;
    }

    @Transactional
    public LostFound confirmFound(Long id, boolean confirmed, User admin) {
        LostFound lostFound = lostFoundRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        if (!"pending_found".equals(lostFound.getStatus())) {
            throw new RuntimeException("该记录不是待确认找到状态");
        }

        if (confirmed) {
            lostFound.setStatus("found");
        } else {
            lostFound.setStatus("active");
        }

        return lostFoundRepository.save(lostFound);
    }

    @Transactional
    public LostFound verifyLostFound(Long id, boolean approved, User admin) {
        LostFound lostFound = lostFoundRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("记录不存在"));

        if (!"PENDING".equals(lostFound.getVerifyStatus())) {
            throw new RuntimeException("该记录已审核过");
        }

        lostFound.setVerifyStatus(approved ? "APPROVED" : "REJECTED");
        lostFound.setVerifiedBy(admin);
        lostFound.setVerifiedAt(LocalDateTime.now());

        LostFound saved = lostFoundRepository.save(lostFound);

        if (approved) {
            pointsService.addPointsForLostFoundApproved(lostFound.getUser(), id);
        }

        return saved;
    }

    private void sendNotificationToAdmins(LostFound lostFound, User user, String type) {
        List<User> admins = userRepository.findByRoleOrderByCreatedAtDesc("ADMIN");
        if (admins == null || admins.isEmpty()) {
            return;
        }

        String title;
        String content;

        if ("LOSTFOUND_NEW".equals(type)) {
            String typeText = "LOST".equals(lostFound.getType()) ? "寻物启事" : "失物招领";
            title = "新" + typeText + "待审核";
            content = "用户 [" + user.getNickname() + "] 发布了新的" + typeText + "：" + lostFound.getTitle() + "，请及时审核。";
        } else if ("LOSTFOUND_FOUND".equals(type)) {
            title = "物品找到待确认";
            content = "用户 [" + user.getNickname() + "] 标记物品已找到：" + lostFound.getTitle() + "，请及时确认。";
        } else {
            return;
        }

        for (User admin : admins) {
            notificationService.createNotification(
                admin,
                title,
                content,
                type,
                lostFound.getId()
            );
        }
    }
}
