package com.campus.market.controller;

import com.campus.market.dto.ApiResponse;
import com.campus.market.entity.Prize;
import com.campus.market.service.PrizeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/prizes")
public class PrizeController {

    @Autowired
    private PrizeService prizeService;

    @GetMapping
    public ApiResponse<List<Prize>> getActivePrizes(
            @RequestParam(required = false) String type) {
        List<Prize> prizes;
        if (type != null && !type.isEmpty()) {
            prizes = prizeService.getActivePrizesByType(type);
        } else {
            prizes = prizeService.getActivePrizes();
        }
        return ApiResponse.success(prizes);
    }

    @GetMapping("/{id}")
    public ApiResponse<Prize> getPrizeById(@PathVariable Long id) {
        Optional<Prize> prize = prizeService.getById(id);
        if (prize.isPresent() && prize.get().getIsActive()) {
            return ApiResponse.success(prize.get());
        }
        return ApiResponse.error("奖品不存在或已下架");
    }
}
