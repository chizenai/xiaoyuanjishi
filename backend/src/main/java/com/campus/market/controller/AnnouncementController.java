package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.entity.Announcement;
import com.campus.market.entity.User;
import com.campus.market.service.AnnouncementService;
import com.campus.market.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ApiResponse<List<Announcement>> getActiveAnnouncements() {
        List<Announcement> announcements = announcementService.getAllActiveAnnouncements();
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
}
