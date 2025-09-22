package com.blossom.interview.dto;

import com.blossom.interview.model.product.Product;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ProductSalesDTO {
    private Product product;
    private Long salesCount;
}
