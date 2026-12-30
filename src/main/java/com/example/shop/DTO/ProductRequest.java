package com.example.shop.DTO;

import java.math.BigDecimal;

public record ProductRequest(
        String productName,
        BigDecimal price,
        Integer stockQuantity
) {
    public long productId() {
        return 0;
    }
}


