package org.example.devfolio.controller;

import org.example.devfolio.dto.ApiResponse;
import org.example.devfolio.dto.RiskAnalysisDTO;
import org.example.devfolio.service.RiskAnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for risk analysis.
 * Provides endpoints for volatility, Value at Risk (VaR), Sharpe ratio, and risk metrics.
 */
@RestController
@RequestMapping("/api/risk")
public class RiskAnalysisController {

    @Autowired
    private RiskAnalysisService riskAnalysisService;

    /**
     * Calculate risk metrics for a specific holding.
     * POST /api/risk/holdings/{holdingId}
     */
    @PostMapping("/holdings/{holdingId}")
    public ResponseEntity<ApiResponse<RiskAnalysisDTO>> calculateHoldingRisk(
            @PathVariable Long holdingId) {
        RiskAnalysisDTO riskMetrics = riskAnalysisService.calculateRiskMetrics(holdingId);
        ApiResponse<RiskAnalysisDTO> response = ApiResponse.<RiskAnalysisDTO>builder()
                .status(201)
                .message("Risk metrics calculated successfully")
                .data(riskMetrics)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get latest risk metrics for a holding.
     * GET /api/risk/holdings/{holdingId}
     */
    @GetMapping("/holdings/{holdingId}")
    public ResponseEntity<ApiResponse<RiskAnalysisDTO>> getHoldingRisk(
            @PathVariable Long holdingId) {
        RiskAnalysisDTO riskMetrics = riskAnalysisService.getLatestRiskMetrics(holdingId);
        ApiResponse<RiskAnalysisDTO> response = ApiResponse.<RiskAnalysisDTO>builder()
                .status(200)
                .message("Risk metrics retrieved successfully")
                .data(riskMetrics)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Calculate portfolio-level risk metrics.
     * POST /api/risk/portfolio
     */
    @PostMapping("/portfolio")
    public ResponseEntity<ApiResponse<RiskAnalysisDTO>> calculatePortfolioRisk() {
        RiskAnalysisDTO riskMetrics = riskAnalysisService.calculatePortfolioRiskMetrics();
        ApiResponse<RiskAnalysisDTO> response = ApiResponse.<RiskAnalysisDTO>builder()
                .status(201)
                .message("Portfolio risk metrics calculated successfully")
                .data(riskMetrics)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get portfolio-level risk metrics.
     * GET /api/risk/portfolio
     */
    @GetMapping("/portfolio")
    public ResponseEntity<ApiResponse<RiskAnalysisDTO>> getPortfolioRisk() {
        RiskAnalysisDTO riskMetrics = riskAnalysisService.calculatePortfolioRiskMetrics();
        ApiResponse<RiskAnalysisDTO> response = ApiResponse.<RiskAnalysisDTO>builder()
                .status(200)
                .message("Portfolio risk metrics retrieved successfully")
                .data(riskMetrics)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }
}
