package com.blossom.interview.model.payment;

import jakarta.persistence.Entity;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PaypalPayment extends Payment {
    private String paypalAccount;
}
