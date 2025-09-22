package com.blossom.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserOrdersDTO {
    private String username;
    private int totalOrders;
}
