package com.pipeline.orderservice.service;

import com.pipeline.orderservice.dto.OrderDTO;
import com.pipeline.orderservice.exception.OrderNotFoundException;
import com.pipeline.orderservice.model.Order;
import com.pipeline.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    public void testGetOrderById_Success() {
        Order order = Order.builder()
                .id(1L)
                .username("john_doe")
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.valueOf(150.00))
                .status("PENDING")
                .orderDate(LocalDateTime.now())
                .build();

        Mockito.when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderDTO result = orderService.getOrderById(1L);

        Assertions.assertNotNull(result);
        Assertions.assertEquals("john_doe", result.getUsername());
        Assertions.assertEquals(BigDecimal.valueOf(150.00), result.getTotalAmount());
    }

    @Test
    public void testGetOrderById_NotFound() {
        Mockito.when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThrows(OrderNotFoundException.class, () -> {
            orderService.getOrderById(1L);
        });
    }

    @Test
    public void testCancelOrder_Success() {
        Order order = Order.builder()
                .id(1L)
                .username("john_doe")
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.valueOf(150.00))
                .status("PENDING")
                .orderDate(LocalDateTime.now())
                .build();

        Mockito.when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        Mockito.when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderDTO result = orderService.cancelOrder(1L, "john_doe");

        Assertions.assertNotNull(result);
        Assertions.assertEquals("CANCELLED", result.getStatus());
    }

    @Test
    public void testCancelOrder_Unauthorized() {
        Order order = Order.builder()
                .id(1L)
                .username("john_doe")
                .items(new ArrayList<>())
                .totalAmount(BigDecimal.valueOf(150.00))
                .status("PENDING")
                .orderDate(LocalDateTime.now())
                .build();

        Mockito.when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            orderService.cancelOrder(1L, "jane_doe");
        });
    }
}
