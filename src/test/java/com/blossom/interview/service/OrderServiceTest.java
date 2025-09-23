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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private PaymentRepository paymentRepository;
    @Mock
    private ProductRepository productRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product1;
    private Product product2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = User.builder().id(1L).username("Test User").build();
        product1 = Product.builder().id(10L).name("Prod 1").price(100.0).build();
        product2 = Product.builder().id(11L).name("Prod 2").price(200.0).build();
    }

    @Test
    void createOrder_shouldCreateOrderAndPayment() {
        // given
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(productRepository.findAllById(Arrays.asList(10L, 11L)))
                .thenReturn(Arrays.asList(product1, product2));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order order = invocation.getArgument(0);
                    order.setId(100L);
                    return order;
                });

        when(paymentRepository.save(any(SimulatedPayment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Order order = orderService.createOrder(1L, Arrays.asList(10L, 11L));

        // then
        assertThat(order.getId()).isEqualTo(100L);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(order.getTotal()).isEqualTo(300.0);

        verify(orderRepository, times(2)).save(any(Order.class));
        verify(paymentRepository, times(1)).save(any(SimulatedPayment.class));
    }


    @Test
    void createOrder_shouldFailIfUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                orderService.createOrder(99L, List.of(10L)));
    }

    @Test
    void getUserOrders_shouldReturnOrdersWithStatus() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.findByUserAndStatus(user, OrderStatus.PAID))
                .thenReturn(List.of(Order.builder().id(200L).status(OrderStatus.PAID).build()));

        List<Order> result = orderService.getUserOrders(1L, OrderStatus.PAID);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void getUserOrders_shouldReturnOrdersWithoutStatus() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(orderRepository.findByUser(user))
                .thenReturn(List.of(Order.builder().id(201L).status(OrderStatus.PENDING).build()));

        List<Order> result = orderService.getUserOrders(1L, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getStatus()).isEqualTo(OrderStatus.PENDING);
    }
}
