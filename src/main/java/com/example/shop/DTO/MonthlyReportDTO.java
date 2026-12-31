
package com.example.shop.DTO;

import java.math.BigDecimal;
import java.util.List;

public record MonthlyReportDTO(
        String month,
        int year,
        long totalOrders,
        long totalItemsSold,
        BigDecimal totalRevenue,
        List<ProductSalesDTO> productSales
) {
}
