package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.PageResponse;
import com.campus.market.entity.Notification;
import com.campus.market.entity.User;
import com.campus.market.service.AuthService;
import com.campus.market.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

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
    public ApiResponse<PageResponse<Notification>> getMyNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            User user = getCurrentUser();
            Page<Notification> notificationsPage = notificationService.getUserNotifications(user, page, size);
            return ApiResponse.success(PageResponse.fromPage(notificationsPage));
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/unread")
    public ApiResponse<PageResponse<Notification>> getUnreadNotifications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            User user = getCurrentUser();
            Page<Notification> notificationsPage = notificationService.getUnreadNotifications(user, page, size);
            return ApiResponse.success(PageResponse.fromPage(notificationsPage));
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/count")
    public ApiResponse<Map<String, Object>> getUnreadCount() {
        try {
            User user = getCurrentUser();
            long count = notificationService.getUnreadCount(user);
            Map<String, Object> result = new HashMap<>();
            result.put("count", count);
            return ApiResponse.success(result);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/read")
    public ApiResponse<String> markAsRead(@PathVariable Long id) {
        try {
            User user = getCurrentUser();
            notificationService.markAsRead(id, user);
            return ApiResponse.success("已标记为已读", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/read-all")
    public ApiResponse<String> markAllAsRead() {
        try {
            User user = getCurrentUser();
            notificationService.markAllAsRead(user);
            return ApiResponse.success("已全部标记为已读", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
