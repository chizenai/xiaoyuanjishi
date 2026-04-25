package com.campus.market.repository;

import com.campus.market.entity.LostFound;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LostFoundRepository extends JpaRepository<LostFound, Long> {
    List<LostFound> findByStatusOrderByCreatedAtDesc(String status);
    List<LostFound> findByTypeAndStatusOrderByCreatedAtDesc(String type, String status);
    List<LostFound> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<LostFound> findByVerifyStatusOrderByCreatedAtDesc(String verifyStatus);
    List<LostFound> findAllByOrderByCreatedAtDesc();
    
    Page<LostFound> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    Page<LostFound> findByTypeAndStatusOrderByCreatedAtDesc(String type, String status, Pageable pageable);
    Page<LostFound> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    Page<LostFound> findByVerifyStatusOrderByCreatedAtDesc(String verifyStatus, Pageable pageable);
    Page<LostFound> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    List<LostFound> findByStatusAndVerifyStatusOrderByCreatedAtDesc(String status, String verifyStatus);
    List<LostFound> findByTypeAndStatusAndVerifyStatusOrderByCreatedAtDesc(String type, String status, String verifyStatus);
    
    Page<LostFound> findByStatusAndVerifyStatusOrderByCreatedAtDesc(String status, String verifyStatus, Pageable pageable);
    Page<LostFound> findByTypeAndStatusAndVerifyStatusOrderByCreatedAtDesc(String type, String status, String verifyStatus, Pageable pageable);
    
    @Query("SELECT l FROM LostFound l WHERE l.status = :status AND l.verifyStatus = :verifyStatus AND (LOWER(l.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(l.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY l.createdAt DESC")
    List<LostFound> searchLostFoundWithVerifyStatus(String keyword, String status, String verifyStatus);
    
    @Query("SELECT l FROM LostFound l WHERE l.status = :status AND l.verifyStatus = :verifyStatus AND (LOWER(l.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(l.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<LostFound> searchLostFoundWithVerifyStatus(String keyword, String status, String verifyStatus, Pageable pageable);
    
    @Query("SELECT l FROM LostFound l WHERE l.status = :status AND (LOWER(l.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(l.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY l.createdAt DESC")
    List<LostFound> searchLostFound(String keyword, String status);
    
    @Query("SELECT l FROM LostFound l WHERE l.status = :status AND (LOWER(l.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(l.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<LostFound> searchLostFound(String keyword, String status, Pageable pageable);
}
