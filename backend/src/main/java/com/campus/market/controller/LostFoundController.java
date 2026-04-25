package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.CreateLostFoundRequest;
import com.campus.market.dto.PageResponse;
import com.campus.market.entity.LostFound;
import com.campus.market.entity.User;
import com.campus.market.service.AuthService;
import com.campus.market.service.LostFoundService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/lostfound")
public class LostFoundController {

    @Autowired
    private LostFoundService lostFoundService;

    @Autowired
    private AuthService authService;

    @GetMapping
    public ApiResponse<PageResponse<LostFound>> getAllLostFound(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Page<LostFound> itemsPage;
        if (keyword != null && !keyword.isEmpty()) {
            itemsPage = lostFoundService.searchLostFound(keyword, page, size);
        } else if (type != null && !type.isEmpty()) {
            itemsPage = lostFoundService.getLostFoundByType(type, page, size);
        } else {
            itemsPage = lostFoundService.getAllLostFound(page, size);
        }
        
        itemsPage.getContent().forEach(item -> {
            if (item.getUser() != null) {
                item.getUser().setPassword(null);
            }
        });
        
        return ApiResponse.success(PageResponse.fromPage(itemsPage));
    }

    @GetMapping("/{id}")
    public ApiResponse<LostFound> getLostFoundById(@PathVariable Long id) {
        Optional<LostFound> itemOpt = lostFoundService.getLostFoundById(id);
        if (itemOpt.isEmpty()) {
            return ApiResponse.error("记录不存在");
        }
        
        LostFound item = itemOpt.get();
        if (item.getUser() != null) {
            item.getUser().setPassword(null);
        }
        
        return ApiResponse.success(item);
    }

    @GetMapping("/user/{userId}")
    public ApiResponse<PageResponse<LostFound>> getLostFoundByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<LostFound> itemsPage = lostFoundService.getLostFoundByUserId(userId, page, size);
        itemsPage.getContent().forEach(item -> {
            if (item.getUser() != null) {
                item.getUser().setPassword(null);
            }
        });
        return ApiResponse.success(PageResponse.fromPage(itemsPage));
    }

    @PostMapping
    public ApiResponse<LostFound> createLostFound(@Valid @RequestBody CreateLostFoundRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        String username = authentication.getName();
        User user = authService.getByUsername(username);
        
        try {
            LostFound item = lostFoundService.createLostFound(request, user);
            if (item.getUser() != null) {
                item.getUser().setPassword(null);
            }
            return ApiResponse.success("发布成功", item);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<LostFound> updateLostFound(@PathVariable Long id, @Valid @RequestBody CreateLostFoundRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        String username = authentication.getName();
        User user = authService.getByUsername(username);
        
        try {
            LostFound item = lostFoundService.updateLostFound(id, request, user);
            if (item.getUser() != null) {
                item.getUser().setPassword(null);
            }
            return ApiResponse.success("更新成功", item);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteLostFound(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        String username = authentication.getName();
        User user = authService.getByUsername(username);
        
        try {
            lostFoundService.deleteLostFound(id, user);
            return ApiResponse.success("删除成功", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/found")
    public ApiResponse<LostFound> markAsFound(@PathVariable Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ApiResponse.error("请先登录");
        }

        String username = authentication.getName();
        User user = authService.getByUsername(username);
        
        try {
            LostFound item = lostFoundService.markAsFound(id, user);
            if (item.getUser() != null) {
                item.getUser().setPassword(null);
            }
            return ApiResponse.success("标记成功", item);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
