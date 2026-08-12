package com.brokerage.dto;

import com.brokerage.domain.OrderSide;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record CreateOrderRequest(
        @NotBlank String customerId,
        @NotBlank String assetName,
        @NotNull OrderSide orderSide,
        @Positive int size,
        @NotNull @Positive BigDecimal price
) {
}
