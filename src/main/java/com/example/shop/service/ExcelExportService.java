
package com.example.shop.service;

import com.example.shop.DTO.MonthlyReportDTO;
import com.example.shop.DTO.ProductSalesDTO;
import com.example.shop.entity.Order;
import com.example.shop.entity.OrderItem;
import com.example.shop.repository.OrderRepository;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import com.example.shop.entity.Product;
import com.example.shop.entity.Customer;
import com.example.shop.repository.ProductRepository;
import com.example.shop.repository.CustomerRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;

@Service
public class ExcelExportService {

    private final OrderRepository orderRepository;
    private final AdminReportService adminReportService;

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    public ExcelExportService(
            OrderRepository orderRepository,
            AdminReportService adminReportService,
            ProductRepository productRepository,
            CustomerRepository customerRepository) {

        this.orderRepository = orderRepository;
        this.adminReportService = adminReportService;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public byte[] exportMonthlyReport(int month, int year) throws IOException {

        MonthlyReportDTO report =
                adminReportService.getMonthlyReportData(month, year);

        List<Order> orders = orderRepository.findAll();

        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            // Create header style
            CellStyle headerStyle = workbook.createCellStyle();

            Font headerFont = workbook.createFont();
            headerFont.setBold(true);

            headerStyle.setFont(headerFont);

            // Create Monthly Report sheet
            Sheet sheet = workbook.createSheet("Monthly Report");

            // Report title
            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("MONTHLY SALES REPORT");

            // Report information
            Row monthRow = sheet.createRow(2);
            monthRow.createCell(0).setCellValue("Month");
            monthRow.createCell(1).setCellValue(report.month());

            Row yearRow = sheet.createRow(3);
            yearRow.createCell(0).setCellValue("Year");
            yearRow.createCell(1).setCellValue(report.year());

            // Summary
            Row summaryRow = sheet.createRow(5);
            summaryRow.createCell(0).setCellValue("Total Orders");
            summaryRow.createCell(1).setCellValue(report.totalOrders());

            Row itemsRow = sheet.createRow(6);
            itemsRow.createCell(0).setCellValue("Total Items Sold");
            itemsRow.createCell(1).setCellValue(report.totalItemsSold());

            Row revenueRow = sheet.createRow(7);
            revenueRow.createCell(0).setCellValue("Total Revenue");
            revenueRow.createCell(1).setCellValue(
                    report.totalRevenue().doubleValue()
            );



            // Product sales table
            String[] headers = {
                    "Product Name",
                    "Quantity Sold",
                    "Total Income"
            };

            Row headerRow = sheet.createRow(9);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            int rowNumber = 10;

            for (ProductSalesDTO product : report.productSales()) {

                Row row = sheet.createRow(rowNumber++);

                row.createCell(0).setCellValue(product.productName());
                row.createCell(1).setCellValue(product.quantitySold());

                row.createCell(2).setCellValue(
                        product.totalIncome().doubleValue()
                );
            }

            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Create Orders sheet
            createOrdersSheet(workbook, orders, headerStyle);

            // Create Order Items sheet
            createOrderItemsSheet(workbook, orders, headerStyle);

            List<Product> products = productRepository.findAll();

            List<Customer> customers = customerRepository.findAll();

            createProductsSheet(workbook, products, headerStyle);

            createCustomersSheet(workbook, customers, headerStyle);

            createDashboardSheet(
                    workbook,
                    report,
                    products,
                    customers,
                    headerStyle
            );

            createProductSalesSheet(
                    workbook,
                    report,
                    headerStyle
            );
            // Generate Excel file
            workbook.write(outputStream);

            return outputStream.toByteArray();

        }

    }

    // Create Orders sheet
    private void createOrdersSheet(
            Workbook workbook,
            List<Order> orders,
            CellStyle headerStyle) {

        Sheet sheet = workbook.createSheet("Orders");

        String[] headers = {
                "Order ID",
                "Customer ID",
                "Order Date",
                "Total Amount"
        };

        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNumber = 1;

        for (Order order : orders) {

            Row row = sheet.createRow(rowNumber++);

            row.createCell(0).setCellValue(order.getId());

            row.createCell(1).setCellValue(
                    order.getCustomer().getId()
            );

            row.createCell(2).setCellValue(
                    order.getOrderDate().toString()
            );

            row.createCell(3).setCellValue(
                    order.getTotalAmount().doubleValue()
            );
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    // Create Order Items sheet
    private void createOrderItemsSheet(
            Workbook workbook,
            List<Order> orders,
            CellStyle headerStyle) {

        Sheet sheet = workbook.createSheet("Order Items");

        String[] headers = {
                "Order ID",
                "Order Item ID",
                "Product Name",
                "Quantity"
        };

        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNumber = 1;

        for (Order order : orders) {

            for (OrderItem item : order.getOrderItems()) {

                Row row = sheet.createRow(rowNumber++);

                row.createCell(0).setCellValue(order.getId());

                row.createCell(1).setCellValue(item.getId());

                row.createCell(2).setCellValue(
                        item.getProduct().getProductName()
                );

                row.createCell(3).setCellValue(
                        item.getQuantity()
                );
            }
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void createProductsSheet(
            Workbook workbook,
            List<Product> products,
            CellStyle headerStyle) {

        Sheet sheet = workbook.createSheet("Products");

        String[] headers = {
                "Product ID",
                "Product Name",
                "Price",
                "Remaining Stock",
                "Active"
        };

        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNumber = 1;

        for (Product product : products) {

            Row row = sheet.createRow(rowNumber++);

            row.createCell(0).setCellValue(product.getProductId());

            row.createCell(1).setCellValue(product.getProductName());

            row.createCell(2).setCellValue(
                    product.getPrice().doubleValue()
            );

            row.createCell(3).setCellValue(product.getStockQuantity());

            row.createCell(4).setCellValue(product.isActive());
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }


    private void createCustomersSheet(
            Workbook workbook,
            List<Customer> customers,
            CellStyle headerStyle) {

        Sheet sheet = workbook.createSheet("Customers");

        String[] headers = {
                "Customer ID",
                "Customer Name",
                "Email"
        };

        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNumber = 1;

        for (Customer customer : customers) {

            Row row = sheet.createRow(rowNumber++);

            row.createCell(0).setCellValue(customer.getId());

            row.createCell(1).setCellValue(customer.getName());

            row.createCell(2).setCellValue(customer.getEmail());
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }


    private void createDashboardSheet(
            Workbook workbook,
            MonthlyReportDTO report,
            List<Product> products,
            List<Customer> customers,
            CellStyle headerStyle) {

        Sheet sheet = workbook.createSheet("Dashboard Summary");

        Row titleRow = sheet.createRow(0);
        titleRow.createCell(0).setCellValue("SHOP DASHBOARD SUMMARY");

        String[] headers = {"Metric", "Value"};

        Row headerRow = sheet.createRow(2);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        String[] metrics = {
                "Total Orders",
                "Total Items Sold",
                "Total Revenue",
                "Total Products",
                "Total Customers"
        };

        Object[] values = {
                report.totalOrders(),
                report.totalItemsSold(),
                report.totalRevenue().doubleValue(),
                products.size(),
                customers.size()
        };

        for (int i = 0; i < metrics.length; i++) {

            Row row = sheet.createRow(i + 3);

            row.createCell(0).setCellValue(metrics[i]);

            if (values[i] instanceof Number) {
                row.createCell(1).setCellValue(
                        ((Number) values[i]).doubleValue()
                );
            }
        }

        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }


    private void createProductSalesSheet(
            Workbook workbook,
            MonthlyReportDTO report,
            CellStyle headerStyle) {

        Sheet sheet = workbook.createSheet("Product Sales");

        String[] headers = {
                "Product Name",
                "Quantity Sold",
                "Total Income"
        };

        Row headerRow = sheet.createRow(0);

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNumber = 1;

        for (ProductSalesDTO product : report.productSales()) {

            Row row = sheet.createRow(rowNumber++);

            row.createCell(0).setCellValue(product.productName());

            row.createCell(1).setCellValue(product.quantitySold());

            row.createCell(2).setCellValue(
                    product.totalIncome().doubleValue()
            );
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    @Transactional(readOnly = true)
    public void saveCurrentReport() {

        YearMonth currentMonth = YearMonth.now();

        try {
            byte[] excelFile = exportMonthlyReport(
                    currentMonth.getMonthValue(),
                    currentMonth.getYear()
            );

            Path folder = Path.of("exports");

            Files.createDirectories(folder);

            Path file = folder.resolve("shop_report.xlsx");

            Files.write(file, excelFile);

            System.out.println("Excel report updated: " + file.toAbsolutePath());

        } catch (IOException e) {
            System.err.println("Could not update Excel report: " + e.getMessage());
        }
    }



}
