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

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrder(
            @PathVariable Long id,
            @RequestParam OrderStatus status
    ) {
        return ResponseEntity.ok(orderService.updateOrder(id, status));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/total")
    public ResponseEntity<Double> calculateTotal(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.calculateTotal(id));
    }

    @GetMapping("/user/{userId}/total")
    public ResponseEntity<Double> calculateUserTotal(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.calculateUserTotal(userId));
    }
}
