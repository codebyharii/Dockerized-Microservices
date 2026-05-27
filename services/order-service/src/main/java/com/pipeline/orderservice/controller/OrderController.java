package com.pipeline.orderservice.controller;

import com.pipeline.orderservice.dto.OrderDTO;
import com.pipeline.orderservice.dto.OrderRequest;
import com.pipeline.orderservice.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public ResponseEntity<List<OrderDTO>> getOrders(Principal principal) {
        return ResponseEntity.ok(orderService.getOrdersByUsername(principal.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PostMapping
    public ResponseEntity<OrderDTO> placeOrder(@RequestBody OrderRequest orderRequest, 
                                               @RequestHeader("Authorization") String authHeader) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return new ResponseEntity<>(orderService.placeOrder(orderRequest, username, authHeader), HttpStatus.CREATED);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable Long id, Principal principal) {
        return ResponseEntity.ok(orderService.cancelOrder(id, principal.getName()));
    }
}
