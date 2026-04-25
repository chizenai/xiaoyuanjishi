package com.campus.market.controller.admin;

import com.campus.market.dto.ApiResponse;
import com.campus.market.entity.LostFound;
import com.campus.market.entity.User;
import com.campus.market.service.AuthService;
import com.campus.market.service.LostFoundService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/lostfound")
public class AdminLostFoundController {

    @Autowired
    private LostFoundService lostFoundService;

    @Autowired
    private AuthService authService;

    private User getCurrentAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.getByUsername(username);
    }

    @GetMapping
    public ApiResponse<List<LostFound>> getAllLostFound(
            @RequestParam(required = false) String verifyStatus) {
        List<LostFound> list;
        if (verifyStatus != null && !verifyStatus.isEmpty()) {
            list = lostFoundService.getByVerifyStatus(verifyStatus);
        } else {
            list = lostFoundService.getAllForAdmin();
        }
        return ApiResponse.success(list);
    }

    @PutMapping("/{id}/verify")
    public ApiResponse<LostFound> verifyLostFound(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request) {
        try {
            User admin = getCurrentAdmin();
            Boolean approved = request.get("approved");
            if (approved == null) {
                return ApiResponse.error("请指定审核结果");
            }
            LostFound lostFound = lostFoundService.verifyLostFound(id, approved, admin);
            return ApiResponse.success(approved ? "审核通过" : "审核拒绝", lostFound);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/confirm-found")
    public ApiResponse<LostFound> confirmFound(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> request) {
        try {
            User admin = getCurrentAdmin();
            Boolean confirmed = request.get("confirmed");
            if (confirmed == null) {
                return ApiResponse.error("请指定确认结果");
            }
            LostFound lostFound = lostFoundService.confirmFound(id, confirmed, admin);
            return ApiResponse.success(confirmed ? "已确认找到" : "已驳回找到申请", lostFound);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
