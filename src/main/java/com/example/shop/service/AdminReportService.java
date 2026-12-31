package com.example.shop.service;

import com.example.shop.DTO.MonthlyReportDTO;
import com.example.shop.DTO.ProductSalesDTO;
import com.example.shop.entity.Order;
import com.example.shop.entity.OrderItem;
import com.example.shop.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class AdminReportService {

    private final OrderRepository orderRepository;

    public AdminReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public String getMonthlyReport(int month, int year) {

        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.plusMonths(1).atDay(1).atStartOfDay();

        List<Order> orders =
                orderRepository
                        .findByOrderDateGreaterThanEqualAndOrderDateLessThan(
                                start, end);

        long totalOrders = orders.size();
        long totalItemsSold = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        Map<String, Long> quantities = new LinkedHashMap<>();
        Map<String, BigDecimal> incomes = new LinkedHashMap<>();

        for (Order order : orders) {

            totalRevenue = totalRevenue.add(order.getTotalAmount());

            for (OrderItem item : order.getOrderItems()) {

                String productName = item.getProduct().getProductName();

                long quantity = item.getQuantity();

                BigDecimal income = item.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(quantity));

                totalItemsSold += quantity;

                quantities.merge(productName, quantity, Long::sum);
                incomes.merge(productName, income, BigDecimal::add);
            }
        }

        StringBuilder report = new StringBuilder();

        String monthName = yearMonth.getMonth()
                .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

        report.append("========== MONTHLY ORDER REPORT ==========\n\n");
        report.append("Month: ").append(monthName).append(" ").append(year).append("\n\n");



        report.append("-------------------------------------------\n");
        report.append(String.format("%-15s %-18s %s%n",
                "Item", "Quantity Sold", "Total Income"));
        report.append("-------------------------------------------\n");

        for (String productName : quantities.keySet()) {

            report.append(String.format("%-15s %-18d %s%n",
                    productName,
                    quantities.get(productName),
                    incomes.get(productName).toPlainString()));
        }

        report.append("\n===========================================\n");
        report.append("Total Revenue: ").append(totalRevenue.toPlainString()).append("\n");
        report.append("Total Orders: ").append(totalOrders).append("\n");
        report.append("Total Items Sold: ").append(totalItemsSold).append("\n\n");

        return report.toString();
    }


    @Transactional(readOnly = true)
    public MonthlyReportDTO getMonthlyReportData(int month, int year) {

        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDateTime start = yearMonth.atDay(1).atStartOfDay();
        LocalDateTime end = yearMonth.plusMonths(1).atDay(1).atStartOfDay();

        List<Order> orders =
                orderRepository.findByOrderDateGreaterThanEqualAndOrderDateLessThan(
                        start, end);

        long totalItemsSold = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;

        Map<String, Long> quantities = new LinkedHashMap<>();
        Map<String, BigDecimal> incomes = new LinkedHashMap<>();

        for (Order order : orders) {

            totalRevenue = totalRevenue.add(order.getTotalAmount());

            for (OrderItem item : order.getOrderItems()) {

                String productName = item.getProduct().getProductName();

                long quantity = item.getQuantity();

                BigDecimal income = item.getProduct().getPrice()
                        .multiply(BigDecimal.valueOf(quantity));

                totalItemsSold += quantity;

                quantities.merge(productName, quantity, Long::sum);
                incomes.merge(productName, income, BigDecimal::add);
            }
        }

        List<ProductSalesDTO> productSales = new ArrayList<>();

        for (String productName : quantities.keySet()) {

            productSales.add(new ProductSalesDTO(
                    productName,
                    quantities.get(productName),
                    incomes.get(productName)
            ));
        }

        String monthName = yearMonth.getMonth()
                .getDisplayName(TextStyle.FULL, Locale.ENGLISH);

        return new MonthlyReportDTO(
                monthName,
                year,
                orders.size(),
                totalItemsSold,
                totalRevenue,
                productSales
        );
    }

}