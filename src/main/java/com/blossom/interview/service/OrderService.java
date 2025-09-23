package com.blossom.interview.service;

import com.blossom.interview.model.order.Order;
import com.blossom.interview.model.order.OrderStatus;
import com.blossom.interview.model.payment.SimulatedPayment;
import com.blossom.interview.model.product.Product;
import com.blossom.interview.model.user.User;
import com.blossom.interview.repository.OrderRepository;
import com.blossom.interview.repository.PaymentRepository;
import com.blossom.interview.repository.ProductRepository;
import com.blossom.interview.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /**
     * Create order
     */
    @Transactional
    public Order createOrder(Long userId, List<Long> productIds) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Product> products = productRepository.findAllById(productIds);

        double total = products.stream().mapToDouble(Product::getPrice).sum();

        Order order = Order.builder()
                .user(user)
                .products(products)
                .total(total)
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        SimulatedPayment payment = (SimulatedPayment) SimulatedPayment.builder()
                .order(savedOrder)
                .amount(BigDecimal.valueOf(savedOrder.getTotal()))
                .createdAt(LocalDateTime.now())
                .build();

        paymentRepository.save(payment);

        savedOrder.setStatus(OrderStatus.PAID);
        return orderRepository.save(savedOrder);
    }

    /**
     * Get orders for user with optional status filter
     */
    public List<Order> getUserOrders(Long userId, OrderStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (status != null) {
            return orderRepository.findByUserAndStatus(user, status);
        }
        return orderRepository.findByUser(user);
    }

    /**
     * Get order by ID
     */
    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    /**
     * Update order status
     */
    @Transactional
    public Order updateOrder(Long id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(status);
        return orderRepository.save(order);
    }

    /**
     * Delete order by ID
     */
    @Transactional
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Order not found");
        }
        orderRepository.deleteById(id);
    }

    /**
     * Calculate total for a specific order
     */
    public double calculateTotal(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return order.getTotal();
    }

    /**
     * Calculate total of all orders for a user
     */
    public double calculateUserTotal(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUser(user)
                .stream()
                .mapToDouble(Order::getTotal)
                .sum();
    }
}
