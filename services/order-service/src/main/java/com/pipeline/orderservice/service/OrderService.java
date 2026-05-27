package com.pipeline.orderservice.service;

import com.pipeline.orderservice.dto.*;
import com.pipeline.orderservice.exception.OrderNotFoundException;
import com.pipeline.orderservice.model.Order;
import com.pipeline.orderservice.model.OrderItem;
import com.pipeline.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final WebClient.Builder webClientBuilder;

    @Value("${services.product-service.url}")
    private String productServiceUrl;

    @Value("${services.notification-service.url}")
    private String notificationServiceUrl;

    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByUsername(String username) {
        return orderRepository.findByUsername(username).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order with ID " + id + " not found"));
        return convertToDTO(order);
    }

    @Transactional
    public OrderDTO placeOrder(OrderRequest orderRequest, String username, String authHeader) {
        List<OrderItem> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : orderRequest.getItems()) {
            // 1. Fetch Product details from Product Service
            ProductDTO product = webClientBuilder.build()
                    .get()
                    .uri(productServiceUrl + "/api/products/" + itemReq.getProductId())
                    .header("Authorization", authHeader)
                    .retrieve()
                    .bodyToMono(ProductDTO.class)
                    .block();

            if (product == null) {
                throw new IllegalArgumentException("Product not found: " + itemReq.getProductId());
            }

            if (product.getQuantity() < itemReq.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
            }

            // 2. Calculate subtotal
            BigDecimal itemPrice = product.getPrice();
            BigDecimal itemCost = itemPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(itemCost);

            items.add(OrderItem.builder()
                    .productId(itemReq.getProductId())
                    .quantity(itemReq.getQuantity())
                    .price(itemPrice)
                    .build());

            // 3. Deduct stock from Product Service
            product.setQuantity(product.getQuantity() - itemReq.getQuantity());
            webClientBuilder.build()
                    .put()
                    .uri(productServiceUrl + "/api/products/" + product.getId())
                    .header("Authorization", authHeader)
                    .bodyValue(product)
                    .retrieve()
                    .bodyToMono(ProductDTO.class)
                    .block();
        }

        // 4. Save local Order
        Order order = Order.builder()
                .username(username)
                .items(items)
                .totalAmount(totalAmount)
                .status("PENDING")
                .orderDate(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        // 5. Send notification to Notification Service (Fire and Forget)
        try {
            Map<String, Object> notificationPayload = new HashMap<>();
            notificationPayload.put("recipient", username);
            notificationPayload.put("message", "Your order #" + savedOrder.getId() + " has been placed successfully for amount $" + totalAmount);

            webClientBuilder.build()
                    .post()
                    .uri(notificationServiceUrl + "/api/notifications")
                    .header("Authorization", authHeader)
                    .bodyValue(notificationPayload)
                    .retrieve()
                    .toBodilessEntity()
                    .subscribe(); // Async invocation
        } catch (Exception e) {
            // Keep order successful even if notification fails
            System.err.println("Failed to send notification: " + e.getMessage());
        }

        return convertToDTO(savedOrder);
    }

    @Transactional
    public OrderDTO cancelOrder(Long id, String username) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order with ID " + id + " not found"));

        if (!order.getUsername().equals(username)) {
            throw new IllegalArgumentException("You are not authorized to cancel this order");
        }

        order.setStatus("CANCELLED");
        Order savedOrder = orderRepository.save(order);
        return convertToDTO(savedOrder);
    }

    private OrderDTO convertToDTO(Order order) {
        List<OrderItemDTO> itemsDTO = order.getItems().stream()
                .map(item -> OrderItemDTO.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .quantity(item.getQuantity())
                        .price(item.getPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderDTO.builder()
                .id(order.getId())
                .username(order.getUsername())
                .items(itemsDTO)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .build();
    }
}
