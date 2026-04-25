package com.campus.market.repository;

import com.campus.market.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByStatusOrderByCreatedAtDesc(String status);
    List<Post> findByCategoryAndStatusOrderByCreatedAtDesc(String category, String status);
    List<Post> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    Page<Post> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);
    Page<Post> findByCategoryAndStatusOrderByCreatedAtDesc(String category, String status, Pageable pageable);
    Page<Post> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.status = :status AND (LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY p.createdAt DESC")
    List<Post> searchPosts(String keyword, String status);
    
    @Query("SELECT p FROM Post p WHERE p.status = :status AND (LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Post> searchPosts(String keyword, String status, Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.status = 'active' ORDER BY p.isPinned DESC, p.pinPriority DESC, p.createdAt DESC")
    List<Post> findAllActiveWithPinned();
    
    @Query("SELECT p FROM Post p WHERE p.status = 'active' ORDER BY p.isPinned DESC, p.pinPriority DESC, p.createdAt DESC")
    Page<Post> findAllActiveWithPinned(Pageable pageable);
    
    @Query("SELECT p FROM Post p WHERE p.status = 'active' AND p.category = :category ORDER BY p.isPinned DESC, p.pinPriority DESC, p.createdAt DESC")
    List<Post> findByCategoryActiveWithPinned(String category);
    
    @Query("SELECT p FROM Post p WHERE p.status = 'active' AND p.category = :category ORDER BY p.isPinned DESC, p.pinPriority DESC, p.createdAt DESC")
    Page<Post> findByCategoryActiveWithPinned(String category, Pageable pageable);
}
