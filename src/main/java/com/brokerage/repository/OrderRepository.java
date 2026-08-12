package com.brokerage.repository;

import com.brokerage.domain.Order;
import com.brokerage.domain.OrderSide;
import com.brokerage.domain.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("""
            SELECT o FROM Order o
            WHERE o.customerId = :customerId
              AND o.createDate >= :startDate
              AND o.createDate <= :endDate
              AND (:status IS NULL OR o.status = :status)
              AND (:assetName IS NULL OR o.assetName = :assetName)
              AND (:orderSide IS NULL OR o.orderSide = :orderSide)
            ORDER BY o.createDate DESC
            """)
    List<Order> findByFilters(
            @Param("customerId") String customerId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") OrderStatus status,
            @Param("assetName") String assetName,
            @Param("orderSide") OrderSide orderSide
    );
}
