package com.campus.market.controller.admin;

import com.campus.market.dto.ApiResponse;
import com.campus.market.entity.Prize;
import com.campus.market.service.PrizeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/prizes")
public class AdminPrizeController {

    @Autowired
    private PrizeService prizeService;

    @GetMapping
    public ApiResponse<List<Prize>> getAllPrizes() {
        List<Prize> prizes = prizeService.getAllPrizes();
        return ApiResponse.success(prizes);
    }

    @GetMapping("/{id}")
    public ApiResponse<Prize> getPrizeById(@PathVariable Long id) {
        Optional<Prize> prize = prizeService.getById(id);
        if (prize.isPresent()) {
            return ApiResponse.success(prize.get());
        }
        return ApiResponse.error("奖品不存在");
    }

    @PostMapping
    public ApiResponse<Prize> createPrize(@RequestBody Map<String, Object> request) {
        try {
            String name = (String) request.get("name");
            String description = (String) request.get("description");
            String image = (String) request.get("image");
            Integer points = request.get("points") != null ? ((Number) request.get("points")).intValue() : 0;
            String type = (String) request.get("type");
            Integer pinDays = request.get("pinDays") != null ? ((Number) request.get("pinDays")).intValue() : null;
            Integer stock = request.get("stock") != null ? ((Number) request.get("stock")).intValue() : null;

            if (name == null || name.isEmpty()) {
                return ApiResponse.error("奖品名称不能为空");
            }
            if (points == null || points <= 0) {
                return ApiResponse.error("所需积分必须大于0");
            }
            if (type == null || (!"PIN".equals(type) && !"PHYSICAL".equals(type))) {
                return ApiResponse.error("奖品类型必须是PIN或PHYSICAL");
            }

            Prize prize = prizeService.createPrize(name, description, image, points, type, pinDays, stock);
            return ApiResponse.success("奖品创建成功", prize);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<Prize> updatePrize(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            String name = (String) request.get("name");
            String description = (String) request.get("description");
            String image = (String) request.get("image");
            Integer points = request.get("points") != null ? ((Number) request.get("points")).intValue() : null;
            String type = (String) request.get("type");
            Integer pinDays = request.get("pinDays") != null ? ((Number) request.get("pinDays")).intValue() : null;
            Integer stock = request.get("stock") != null ? ((Number) request.get("stock")).intValue() : null;
            Boolean isActive = (Boolean) request.get("isActive");

            Prize prize = prizeService.updatePrize(id, name, description, image, points, type, pinDays, stock, isActive);
            return ApiResponse.success("奖品更新成功", prize);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deletePrize(@PathVariable Long id) {
        try {
            prizeService.deletePrize(id);
            return ApiResponse.success("奖品删除成功", null);
        } catch (RuntimeException e) {
            return ApiResponse.error(e.getMessage());
        }
    }
}
