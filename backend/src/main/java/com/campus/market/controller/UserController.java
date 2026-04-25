package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.dto.PageResponse;
import com.campus.market.entity.User;
import com.campus.market.service.AuthService;
import com.campus.market.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private AuthService authService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("请先登录");
        }
        String username = authentication.getName();
        return authService.getByUsername(username);
    }

    @GetMapping("/me")
    public ApiResponse<User> getCurrentUserInfo() {
        try {
            User user = getCurrentUser();
            user.setPassword(null);
            return ApiResponse.success(user);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<User> getUserById(@PathVariable Long id) {
        try {
            User user = authService.getById(id);
            user.setPassword(null);
            return ApiResponse.success(user);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/profile")
    public ApiResponse<User> updateProfile(@Valid @RequestBody Map<String, Object> request) {
        try {
            User user = getCurrentUser();
            
            if (request.containsKey("nickname")) {
                String nickname = (String) request.get("nickname");
                if (nickname != null && !nickname.isEmpty()) {
                    user.setNickname(nickname);
                }
            }
            
            if (request.containsKey("email")) {
                String email = (String) request.get("email");
                user.setEmail(email);
            }
            
            if (request.containsKey("avatar")) {
                String avatar = (String) request.get("avatar");
                user.setAvatar(avatar);
            }
            
            User updated = authService.getById(user.getId());
            updated.setNickname(user.getNickname());
            updated.setEmail(user.getEmail());
            updated.setAvatar(user.getAvatar());
            
            updated.setPassword(null);
            return ApiResponse.success("更新成功", updated);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/password")
    public ApiResponse<String> updatePassword(@RequestBody Map<String, String> request) {
        try {
            User user = getCurrentUser();
            
            String oldPassword = request.get("oldPassword");
            String newPassword = request.get("newPassword");
            
            if (oldPassword == null || newPassword == null) {
                return ApiResponse.error("请提供原密码和新密码");
            }
            
            if (newPassword.length() < 6) {
                return ApiResponse.error("新密码长度至少6位");
            }
            
            if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
                return ApiResponse.error("原密码错误");
            }
            
            User updated = authService.getById(user.getId());
            updated.setPassword(passwordEncoder.encode(newPassword));
            
            return ApiResponse.success("密码修改成功", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
