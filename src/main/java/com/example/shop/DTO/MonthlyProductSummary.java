package com.example.shop.DTO;

import java.math.BigDecimal;

public record MonthlyProductSummary (
    String productName,
    Long quantitySold,
    BigDecimal totalIncome){

}
