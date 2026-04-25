package com.campus.market.repository;

import com.campus.market.entity.Prize;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrizeRepository extends JpaRepository<Prize, Long> {
    List<Prize> findByIsActiveTrueOrderByPointsAsc();
    List<Prize> findAllByOrderByCreatedAtDesc();
    List<Prize> findByTypeAndIsActiveTrueOrderByPointsAsc(String type);
}
