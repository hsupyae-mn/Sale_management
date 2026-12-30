package com.example.shop.DTO;

import java.util.List;

public record OrderRequest(
        List<OrderItemRequest> items
) {
}
