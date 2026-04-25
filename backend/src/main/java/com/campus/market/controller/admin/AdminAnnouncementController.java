package com.campus.market.controller.admin;

import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.CreateAnnouncementRequest;
import com.campus.market.entity.Announcement;
import com.campus.market.entity.User;
import com.campus.market.service.AnnouncementService;
import com.campus.market.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/announcements")
public class AdminAnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private AuthService authService;

    private User getCurrentAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.getByUsername(username);
    }

    @GetMapping
    public ApiResponse<List<Announcement>> getAllAnnouncements() {
        List<Announcement> announcements = announcementService.getAllAnnouncements();
        return ApiResponse.success(announcements);
    }

    @GetMapping("/{id}")
    public ApiResponse<Announcement> getAnnouncementById(@PathVariable Long id) {
        try {
            Announcement announcement = announcementService.getById(id);
            return ApiResponse.success(announcement);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PostMapping
    public ApiResponse<Announcement> createAnnouncement(@Valid @RequestBody CreateAnnouncementRequest request) {
        try {
            User admin = getCurrentAdmin();
            Announcement announcement = announcementService.createAnnouncement(
                    request.getTitle(),
                    request.getContent(),
                    admin
            );
            return ApiResponse.success("公告发布成功", announcement);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<Announcement> updateAnnouncement(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates) {
        try {
            String title = (String) updates.get("title");
            String content = (String) updates.get("content");
            Boolean isActive = (Boolean) updates.get("isActive");
            
            Announcement announcement = announcementService.updateAnnouncement(id, title, content, isActive);
            return ApiResponse.success("公告更新成功", announcement);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteAnnouncement(@PathVariable Long id) {
        try {
            announcementService.deleteAnnouncement(id);
            return ApiResponse.success("公告删除成功", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
