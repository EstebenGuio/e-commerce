package com.blossom.interview.service;

import com.blossom.interview.model.order.Order;
import com.blossom.interview.model.order.OrderStatus;
import com.blossom.interview.model.payment.Payment;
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

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /**
     * Create order
     * <p>
     * 1. Check if the user exist
     * 2. Find the products to order
     * 3. Get the total
     * 4. Creates the order
     * 5. Simulates payment
     * 6. Saves order
     *
     * @param userId
     * @param productIds
     * @return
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
     * Get order status
     * <p>
     * 1. Check the user exists
     * 2. return orders
     *
     * @param userId
     * @param status
     * @return
     */
    public List<Order> getUserOrders(Long userId, OrderStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (status != null) {
            return orderRepository.findByUserAndStatus(user, status);
        }
        return orderRepository.findByUser(user);
    }
}
