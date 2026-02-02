package org.example.devfolio.controller;

import org.example.devfolio.dto.ApiResponse;
import org.example.devfolio.service.ReportGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

/**
 * REST Controller for report generation and exports.
 * Provides endpoints for generating performance, risk, transaction, and portfolio reports.
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired
    private ReportGenerationService reportGenerationService;

    /**
     * Generate a comprehensive portfolio report.
     * POST /api/reports/portfolio?startDate=2026-01-01&endDate=2026-01-31
     */
    @PostMapping("/portfolio")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generatePortfolioReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        Map<String, Object> report = reportGenerationService.generatePortfolioReport(startDate, endDate);
        ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                .status(201)
                .message("Portfolio report generated successfully")
                .data(report)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Generate a performance report.
     * POST /api/reports/performance?startDate=2026-01-01&endDate=2026-01-31
     */
    @PostMapping("/performance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generatePerformanceReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        Map<String, Object> report = reportGenerationService.generatePerformanceReport(startDate, endDate);
        ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                .status(201)
                .message("Performance report generated successfully")
                .data(report)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Generate a risk analysis report.
     * POST /api/reports/risk?startDate=2026-01-01&endDate=2026-01-31
     */
    @PostMapping("/risk")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateRiskReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        Map<String, Object> report = reportGenerationService.generateRiskReport(startDate, endDate);
        ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                .status(201)
                .message("Risk analysis report generated successfully")
                .data(report)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Generate a transaction history report.
     * POST /api/reports/transactions?startDate=2026-01-01&endDate=2026-01-31
     */
    @PostMapping("/transactions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateTransactionReport(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        Map<String, Object> report = reportGenerationService.generateTransactionReport(startDate, endDate);
        ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                .status(201)
                .message("Transaction history report generated successfully")
                .data(report)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
