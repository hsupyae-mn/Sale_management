package com.example.shop.controller;

import com.example.shop.service.AdminReportService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final AdminReportService adminReportService;

    public AdminReportController(AdminReportService adminReportService) {
        this.adminReportService = adminReportService;
    }

    @GetMapping("/monthly-orders")
    public String getMonthlyReport(
            @RequestParam int month,
            @RequestParam int year) {

        return adminReportService.getMonthlyReport(month, year);
    }
}