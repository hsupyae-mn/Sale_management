package com.example.shop.DTO;

import java.math.BigDecimal;
import java.util.List;

public record MonthlyOrderSummary (
        int month,
        int year,
        Long totalOrders,
        Long totalItemsSold,
        BigDecimal totalRevenue,
        List<MonthlyProductSummary>products){

}