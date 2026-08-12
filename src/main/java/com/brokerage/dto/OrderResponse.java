package com.brokerage.dto;

import com.brokerage.domain.Order;
import com.brokerage.domain.OrderSide;
import com.brokerage.domain.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Long id,
        String customerId,
        String assetName,
        OrderSide orderSide,
        int size,
        BigDecimal price,
        OrderStatus status,
        LocalDateTime createDate
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                order.getAssetName(),
                order.getOrderSide(),
                order.getSize(),
                order.getPrice(),
                order.getStatus(),
                order.getCreateDate()
        );
    }
}
