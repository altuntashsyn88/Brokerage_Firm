package com.brokerage.service;

import com.brokerage.domain.Asset;
import com.brokerage.domain.Order;
import com.brokerage.domain.OrderSide;
import com.brokerage.domain.OrderStatus;
import com.brokerage.dto.CreateOrderRequest;
import com.brokerage.exception.BusinessException;
import com.brokerage.repository.AssetRepository;
import com.brokerage.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final AssetRepository assetRepository;

    public OrderService(OrderRepository orderRepository, AssetRepository assetRepository) {
        this.orderRepository = orderRepository;
        this.assetRepository = assetRepository;
    }

    @Transactional
    public Order createOrder(CreateOrderRequest request) {
        Order order = new Order(
                request.customerId(),
                request.assetName(),
                request.orderSide(),
                request.size(),
                request.price()
        );

        reserveBalance(order);
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("Order not found: " + orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException("Only pending orders can be canceled");
        }

        releaseBalance(order);
        order.setStatus(OrderStatus.CANCELED);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<Order> listOrders(String customerId, LocalDateTime startDate, LocalDateTime endDate,
                                    OrderStatus status, String assetName, OrderSide orderSide) {
        return orderRepository.findByFilters(customerId, startDate, endDate, status, assetName, orderSide);
    }

    private void reserveBalance(Order order) {
        if (order.getOrderSide() == OrderSide.BUY) {
            Asset tryAsset = findAsset(order.getCustomerId(), Asset.TRY);
            if (tryAsset.getUsableSize().compareTo(order.totalCost()) < 0) {
                throw new BusinessException("Insufficient TRY balance");
            }
            tryAsset.reserve(order.totalCost());
        } else {
            Asset asset = findAsset(order.getCustomerId(), order.getAssetName());
            BigDecimal required = BigDecimal.valueOf(order.getSize());
            if (asset.getUsableSize().compareTo(required) < 0) {
                throw new BusinessException("Insufficient " + order.getAssetName() + " balance");
            }
            asset.reserve(required);
        }
    }

    private void releaseBalance(Order order) {
        if (order.getOrderSide() == OrderSide.BUY) {
            Asset tryAsset = findAsset(order.getCustomerId(), Asset.TRY);
            tryAsset.release(order.totalCost());
        } else {
            Asset asset = findAsset(order.getCustomerId(), order.getAssetName());
            asset.release(BigDecimal.valueOf(order.getSize()));
        }
    }

    private Asset findAsset(String customerId, String assetName) {
        return assetRepository.findByCustomerIdAndAssetName(customerId, assetName)
                .orElseThrow(() -> new BusinessException(
                        "Asset not found for customer " + customerId + ": " + assetName));
    }
}
