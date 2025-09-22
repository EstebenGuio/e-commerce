package com.blossom.interview.controller;

import com.blossom.interview.model.order.Order;
import com.blossom.interview.model.order.OrderStatus;
import com.blossom.interview.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestParam Long userId,
            @RequestBody List<Long> productIds
    ) {
        return ResponseEntity.ok(orderService.createOrder(userId, productIds));
    }

    @GetMapping
    public ResponseEntity<List<Order>> getOrders(
            @RequestParam Long userId,
            @RequestParam(required = false) OrderStatus status
    ) {
        return ResponseEntity.ok(orderService.getUserOrders(userId, status));
    }
}
