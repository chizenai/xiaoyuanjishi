package com.campus.market.repository;

import com.campus.market.entity.PointsRecord;
import com.campus.market.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PointsRecordRepository extends JpaRepository<PointsRecord, Long> {
    List<PointsRecord> findByUserOrderByCreatedAtDesc(User user);
    List<PointsRecord> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    Page<PointsRecord> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    Page<PointsRecord> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
