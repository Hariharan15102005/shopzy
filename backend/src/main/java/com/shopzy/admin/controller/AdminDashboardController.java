package com.shopzy.admin.controller;

import com.shopzy.admin.dto.AdminDtos.AdminDashboardDto;
import com.shopzy.admin.dto.AdminDtos.AdminReportSummaryDto;
import com.shopzy.admin.dto.AdminDtos.SalesAnalyticsDto;
import com.shopzy.admin.service.AdminDashboardAnalyticsService;
import com.shopzy.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Dashboard & Analytics", description = "KPI dashboard, sales analytics, and downloadable reports")
public class AdminDashboardController {

    private final AdminDashboardAnalyticsService analyticsService;

    public AdminDashboardController(AdminDashboardAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard KPIs, revenue series, category performance, and recent activity")
    public ApiResponse<AdminDashboardDto> getDashboard() {
        return ApiResponse.ok("Admin dashboard retrieved", analyticsService.getDashboard());
    }

    @GetMapping("/analytics")
    @Operation(summary = "Get sales analytics breakdown by date, status, payment method, and category")
    public ApiResponse<SalesAnalyticsDto> getAnalytics() {
        return ApiResponse.ok("Sales analytics retrieved", analyticsService.getAnalytics());
    }

    @GetMapping("/reports")
    @Operation(summary = "Get financial, inventory, and coupon summary report")
    public ApiResponse<AdminReportSummaryDto> getReports() {
        return ApiResponse.ok("Report summary generated", analyticsService.getReportSummary());
    }

    @GetMapping("/reports/orders/export")
    @Operation(summary = "Export orders report as CSV")
    public ResponseEntity<byte[]> exportOrdersCsv() {
        String csv = analyticsService.exportOrdersCsv();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv"));
        headers.setContentDisposition(ContentDisposition.attachment().filename("shopzy-orders-report.csv").build());
        return ResponseEntity.ok().headers(headers).body(csv.getBytes(StandardCharsets.UTF_8));
    }
}
