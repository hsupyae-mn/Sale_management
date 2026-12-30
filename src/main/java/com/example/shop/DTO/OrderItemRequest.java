package com.example.shop.DTO;

public record OrderItemRequest(
        Long productId,
        Integer quantity
) {
}
