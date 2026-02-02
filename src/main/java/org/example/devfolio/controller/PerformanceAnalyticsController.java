package org.example.devfolio.controller;

import org.example.devfolio.dto.ApiResponse;
import org.example.devfolio.dto.PerformanceMetricsDTO;
import org.example.devfolio.dto.PortfolioAnalyticsDTO;
import org.example.devfolio.service.PerformanceAnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for performance analytics.
 * Provides endpoints for performance metrics, returns, and portfolio analysis.
 */
@RestController
@RequestMapping("/api/performance")
public class PerformanceAnalyticsController {

    @Autowired
    private PerformanceAnalyticsService performanceAnalyticsService;

    /**
     * Calculate performance metrics for a specific holding.
     * POST /api/performance/holdings/{holdingId}
     */
    @PostMapping("/holdings/{holdingId}")
    public ResponseEntity<ApiResponse<PerformanceMetricsDTO>> calculateHoldingPerformance(
            @PathVariable Long holdingId) {
        PerformanceMetricsDTO metrics = performanceAnalyticsService.calculatePerformanceMetrics(holdingId);
        ApiResponse<PerformanceMetricsDTO> response = ApiResponse.<PerformanceMetricsDTO>builder()
                .status(201)
                .message("Performance metrics calculated successfully")
                .data(metrics)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get latest performance metrics for a holding.
     * GET /api/performance/holdings/{holdingId}
     */
    @GetMapping("/holdings/{holdingId}")
    public ResponseEntity<ApiResponse<PerformanceMetricsDTO>> getHoldingPerformance(
            @PathVariable Long holdingId) {
        PerformanceMetricsDTO metrics = performanceAnalyticsService.getLatestPerformanceMetrics(holdingId);
        ApiResponse<PerformanceMetricsDTO> response = ApiResponse.<PerformanceMetricsDTO>builder()
                .status(200)
                .message("Performance metrics retrieved successfully")
                .data(metrics)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Calculate comprehensive portfolio analytics.
     * POST /api/performance/portfolio
     */
    @PostMapping("/portfolio")
    public ResponseEntity<ApiResponse<PortfolioAnalyticsDTO>> calculatePortfolioAnalytics() {
        PortfolioAnalyticsDTO analytics = performanceAnalyticsService.calculatePortfolioAnalytics();
        ApiResponse<PortfolioAnalyticsDTO> response = ApiResponse.<PortfolioAnalyticsDTO>builder()
                .status(201)
                .message("Portfolio analytics calculated successfully")
                .data(analytics)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get comprehensive portfolio analytics.
     * GET /api/performance/portfolio
     */
    @GetMapping("/portfolio")
    public ResponseEntity<ApiResponse<PortfolioAnalyticsDTO>> getPortfolioAnalytics() {
        PortfolioAnalyticsDTO analytics = performanceAnalyticsService.calculatePortfolioAnalytics();
        ApiResponse<PortfolioAnalyticsDTO> response = ApiResponse.<PortfolioAnalyticsDTO>builder()
                .status(200)
                .message("Portfolio analytics retrieved successfully")
                .data(analytics)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }
}
