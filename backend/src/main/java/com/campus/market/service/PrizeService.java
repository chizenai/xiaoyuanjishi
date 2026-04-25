package com.campus.market.service;

import com.campus.market.entity.Prize;
import com.campus.market.repository.PrizeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class PrizeService {

    @Autowired
    private PrizeRepository prizeRepository;

    public List<Prize> getActivePrizes() {
        return prizeRepository.findByIsActiveTrueOrderByPointsAsc();
    }

    public List<Prize> getActivePrizesByType(String type) {
        return prizeRepository.findByTypeAndIsActiveTrueOrderByPointsAsc(type);
    }

    public List<Prize> getAllPrizes() {
        return prizeRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Prize> getById(Long id) {
        return prizeRepository.findById(id);
    }

    @Transactional
    public Prize createPrize(String name, String description, String image, Integer points, 
                             String type, Integer pinDays, Integer stock) {
        Prize prize = new Prize();
        prize.setName(name);
        prize.setDescription(description);
        prize.setImage(image);
        prize.setPoints(points);
        prize.setType(type);
        prize.setPinDays(pinDays);
        prize.setStock(stock);
        return prizeRepository.save(prize);
    }

    @Transactional
    public Prize updatePrize(Long id, String name, String description, String image, 
                              Integer points, String type, Integer pinDays, Integer stock, 
                              Boolean isActive) {
        Prize prize = prizeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("奖品不存在"));
        
        if (name != null) prize.setName(name);
        if (description != null) prize.setDescription(description);
        if (image != null) prize.setImage(image);
        if (points != null) prize.setPoints(points);
        if (type != null) prize.setType(type);
        if (pinDays != null) prize.setPinDays(pinDays);
        if (stock != null) prize.setStock(stock);
        if (isActive != null) prize.setIsActive(isActive);
        
        return prizeRepository.save(prize);
    }

    @Transactional
    public void decreaseStock(Long prizeId) {
        Prize prize = prizeRepository.findById(prizeId)
                .orElseThrow(() -> new RuntimeException("奖品不存在"));
        
        if (prize.getStock() != null && prize.getStock() <= 0) {
            throw new RuntimeException("奖品库存不足");
        }
        
        if (prize.getStock() != null) {
            prize.setStock(prize.getStock() - 1);
            prizeRepository.save(prize);
        }
    }

    @Transactional
    public void deletePrize(Long id) {
        Prize prize = prizeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("奖品不存在"));
        prizeRepository.delete(prize);
    }
}
