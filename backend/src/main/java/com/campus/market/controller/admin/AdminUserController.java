package com.campus.market.controller.admin;

import com.campus.market.dto.ApiResponse;
import com.campus.market.entity.User;
import com.campus.market.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private AdminUserService adminUserService;

    @GetMapping
    public ApiResponse<List<User>> getAllUsers(
            @RequestParam(required = false) String role) {
        List<User> users;
        if (role != null && !role.isEmpty()) {
            users = adminUserService.getUsersByRole(role);
        } else {
            users = adminUserService.getAllUsers();
        }
        users.forEach(user -> user.setPassword(null));
        return ApiResponse.success(users);
    }

    @GetMapping("/{id}")
    public ApiResponse<User> getUserById(@PathVariable Long id) {
        try {
            User user = adminUserService.getUserById(id);
            user.setPassword(null);
            return ApiResponse.success(user);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/role")
    public ApiResponse<User> updateUserRole(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String role = request.get("role");
            User user = adminUserService.updateUserRole(id, role);
            user.setPassword(null);
            return ApiResponse.success("用户角色更新成功", user);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/points")
    public ApiResponse<User> updateUserPoints(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> request) {
        try {
            Integer points = request.get("points");
            User user = adminUserService.updateUserPoints(id, points);
            user.setPassword(null);
            return ApiResponse.success("用户积分更新成功", user);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/nickname")
    public ApiResponse<User> updateUserNickname(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String nickname = request.get("nickname");
            User user = adminUserService.updateUserNickname(id, nickname);
            user.setPassword(null);
            return ApiResponse.success("用户昵称更新成功", user);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteUser(@PathVariable Long id) {
        try {
            adminUserService.deleteUser(id);
            return ApiResponse.success("用户删除成功", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
