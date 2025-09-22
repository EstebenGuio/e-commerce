package com.blossom.interview.model.payment;

import com.blossom.interview.model.order.Order;
import jakarta.persistence.Entity;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
public class SimulatedPayment extends Payment {

    public SimulatedPayment(Order order, BigDecimal amount) {
        this.setOrder(order);
        this.setAmount(amount);
        this.setCreatedAt(LocalDateTime.now());
    }
}
