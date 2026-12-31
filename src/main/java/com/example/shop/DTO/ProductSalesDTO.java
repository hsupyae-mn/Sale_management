
package com.example.shop.DTO;

import java.math.BigDecimal;

public record ProductSalesDTO(
        String productName,
        long quantitySold,
        BigDecimal totalIncome
) {
}
