package com.brokerage.service;

import com.brokerage.domain.Asset;
import com.brokerage.domain.Order;
import com.brokerage.domain.OrderSide;
import com.brokerage.domain.OrderStatus;
import com.brokerage.dto.CreateOrderRequest;
import com.brokerage.exception.BusinessException;
import com.brokerage.repository.AssetRepository;
import com.brokerage.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private AssetRepository assetRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createBuyOrder_reservesTryBalance() {
        when(assetRepository.reserveUsableSize("C001", Asset.TRY, new BigDecimal("1000"))).thenReturn(1);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateOrderRequest request = new CreateOrderRequest(
                "C001", "THYAO", OrderSide.BUY, 10, new BigDecimal("100"));

        Order result = orderService.createOrder(request);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(assetRepository).reserveUsableSize("C001", Asset.TRY, new BigDecimal("1000"));
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createBuyOrder_rejectsInsufficientTryBalance() {
        when(assetRepository.reserveUsableSize("C001", Asset.TRY, new BigDecimal("20000"))).thenReturn(0);

        CreateOrderRequest request = new CreateOrderRequest(
                "C001", "THYAO", OrderSide.BUY, 200, new BigDecimal("100"));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Insufficient TRY balance");

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createSellOrder_reservesAssetBalance() {
        when(assetRepository.reserveUsableSize("C001", "THYAO", new BigDecimal("30"))).thenReturn(1);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        CreateOrderRequest request = new CreateOrderRequest(
                "C001", "THYAO", OrderSide.SELL, 30, new BigDecimal("150"));

        Order result = orderService.createOrder(request);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(assetRepository).reserveUsableSize("C001", "THYAO", new BigDecimal("30"));
    }

    @Test
    void createSellOrder_rejectsInsufficientAssetBalance() {
        when(assetRepository.reserveUsableSize("C001", "THYAO", new BigDecimal("150"))).thenReturn(0);

        CreateOrderRequest request = new CreateOrderRequest(
                "C001", "THYAO", OrderSide.SELL, 150, new BigDecimal("150"));

        assertThatThrownBy(() -> orderService.createOrder(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Insufficient THYAO balance");
    }

    @Test
    void cancelPendingBuyOrder_releasesTryBalance() {
        Order order = new Order("C001", "THYAO", OrderSide.BUY, 10, new BigDecimal("100"));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(assetRepository.releaseUsableSize("C001", Asset.TRY, new BigDecimal("1000"))).thenReturn(1);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.cancelOrder(1L);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELED);
        verify(assetRepository).releaseUsableSize("C001", Asset.TRY, new BigDecimal("1000"));
    }

    @Test
    void cancelPendingSellOrder_releasesAssetBalance() {
        Order order = new Order("C001", "THYAO", OrderSide.SELL, 30, new BigDecimal("150"));

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(assetRepository.releaseUsableSize("C001", "THYAO", new BigDecimal("30"))).thenReturn(1);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.cancelOrder(1L);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELED);
        verify(assetRepository).releaseUsableSize("C001", "THYAO", new BigDecimal("30"));
    }

    @Test
    void cancelOrder_rejectsNonPendingOrder() {
        Order order = new Order("C001", "THYAO", OrderSide.BUY, 10, new BigDecimal("100"));
        order.setStatus(OrderStatus.MATCHED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Only pending orders can be canceled");
    }

    @Test
    void cancelOrder_rejectsUnknownOrder() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.cancelOrder(99L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Order not found");
    }
}
