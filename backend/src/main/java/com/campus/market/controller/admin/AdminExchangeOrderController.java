package com.campus.market.controller.admin;

import com.campus.market.dto.ApiResponse;
import com.campus.market.entity.ExchangeOrder;
import com.campus.market.entity.User;
import com.campus.market.service.AuthService;
import com.campus.market.service.ExchangeOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/exchange-orders")
public class AdminExchangeOrderController {

    @Autowired
    private ExchangeOrderService exchangeOrderService;

    @Autowired
    private AuthService authService;

    private User getCurrentAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        return authService.getByUsername(username);
    }

    @GetMapping
    public ApiResponse<List<ExchangeOrder>> getAllOrders(
            @RequestParam(required = false) String status) {
        List<ExchangeOrder> orders;
        if (status != null && !status.isEmpty()) {
            orders = exchangeOrderService.getOrdersByStatus(status);
        } else {
            orders = exchangeOrderService.getAllOrders();
        }
        return ApiResponse.success(orders);
    }

    @GetMapping("/{id}")
    public ApiResponse<ExchangeOrder> getOrderById(@PathVariable Long id) {
        try {
            ExchangeOrder order = exchangeOrderService.getById(id);
            return ApiResponse.success(order);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}/process")
    public ApiResponse<ExchangeOrder> processOrder(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            User admin = getCurrentAdmin();
            Boolean approved = (Boolean) request.get("approved");
            String remark = (String) request.get("remark");

            if (approved == null) {
                return ApiResponse.error("请指定处理结果");
            }

            ExchangeOrder order = exchangeOrderService.processOrder(id, approved, admin, remark);
            return ApiResponse.success(approved ? "订单已完成" : "订单已拒绝", order);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
