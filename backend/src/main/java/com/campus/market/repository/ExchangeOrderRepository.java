package com.campus.market.repository;

import com.campus.market.entity.ExchangeOrder;
import com.campus.market.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExchangeOrderRepository extends JpaRepository<ExchangeOrder, Long> {
    List<ExchangeOrder> findByUserOrderByCreatedAtDesc(User user);
    List<ExchangeOrder> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<ExchangeOrder> findAllByOrderByCreatedAtDesc();
    List<ExchangeOrder> findByStatusOrderByCreatedAtDesc(String status);
}
