package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.PageResponse;
import com.campus.market.entity.PointsRecord;
import com.campus.market.entity.User;
import com.campus.market.service.AuthService;
import com.campus.market.service.PointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points")
public class PointsController {

    @Autowired
    private PointsService pointsService;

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

    @PostMapping("/check-in")
    public ApiResponse<Map<String, Object>> checkIn() {
        try {
            User user = getCurrentUser();
            int points = pointsService.checkIn(user);
            
            Map<String, Object> result = new HashMap<>();
            result.put("points", points);
            result.put("totalPoints", user.getPoints());
            result.put("message", "签到成功，获得" + points + "积分");
            
            return ApiResponse.success("签到成功", result);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/records")
    public ApiResponse<PageResponse<PointsRecord>> getMyPointsRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            User user = getCurrentUser();
            Page<PointsRecord> recordsPage = pointsService.getUserPointsRecords(user.getId(), page, size);
            return ApiResponse.success(PageResponse.fromPage(recordsPage));
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> getPointsStatus() {
        try {
            User user = getCurrentUser();
            Map<String, Object> result = new HashMap<>();
            result.put("points", user.getPoints());
            result.put("lastCheckIn", user.getLastCheckIn());
            
            return ApiResponse.success(result);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
