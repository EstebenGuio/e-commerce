package com.blossom.interview.model.payment;

import jakarta.persistence.Entity;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CardPayment extends Payment {
    private String cardNumber;
}
