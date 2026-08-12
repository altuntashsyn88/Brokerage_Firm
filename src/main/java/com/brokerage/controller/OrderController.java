package com.brokerage.controller;

import com.brokerage.domain.OrderSide;
import com.brokerage.domain.OrderStatus;
import com.brokerage.dto.CreateOrderRequest;
import com.brokerage.dto.OrderResponse;
import com.brokerage.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return OrderResponse.from(orderService.createOrder(request));
    }

    @GetMapping
    public List<OrderResponse> listOrders(
            @RequestParam String customerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) String assetName,
            @RequestParam(required = false) OrderSide orderSide) {
        return orderService.listOrders(customerId, startDate, endDate, status, assetName, orderSide)
                .stream()
                .map(OrderResponse::from)
                .toList();
    }

    @DeleteMapping("/{id}")
    public OrderResponse cancelOrder(@PathVariable Long id) {
        return OrderResponse.from(orderService.cancelOrder(id));
    }
}
