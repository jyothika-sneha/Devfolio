package org.example.devfolio.service;

import org.example.devfolio.model.Report;
import org.example.devfolio.repository.HoldingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service layer for report generation and exports.
 * Generates performance reports, transaction history, risk analysis, and portfolio summaries.
 */
@Service
@Transactional
public class ReportGenerationService {

    @Autowired
    private PerformanceAnalyticsService performanceAnalyticsService;

    @Autowired
    private RiskAnalysisService riskAnalysisService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private HoldingRepository holdingRepository;

    /**
     * Generate a comprehensive portfolio report.
     */
    public Map<String, Object> generatePortfolioReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();

        report.put("reportType", "PORTFOLIO_SUMMARY");
        report.put("generatedAt", LocalDateTime.now());
        report.put("periodStartDate", startDate);
        report.put("periodEndDate", endDate);

        // Add portfolio analytics
        report.put("portfolioAnalytics", performanceAnalyticsService.calculatePortfolioAnalytics());

        // Add risk metrics
        report.put("riskMetrics", riskAnalysisService.calculatePortfolioRiskMetrics());

        // Add holdings count
        report.put("totalHoldings", holdingRepository.count());

        return report;
    }

    /**
     * Generate a performance report for a specific period.
     */
    public Map<String, Object> generatePerformanceReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();

        report.put("reportType", "PERFORMANCE");
        report.put("generatedAt", LocalDateTime.now());
        report.put("periodStartDate", startDate);
        report.put("periodEndDate", endDate);

        try {
            report.put("portfolioAnalytics", performanceAnalyticsService.calculatePortfolioAnalytics());
            report.put("status", "SUCCESS");
        } catch (Exception e) {
            report.put("status", "ERROR");
            report.put("error", e.getMessage());
        }

        return report;
    }

    /**
     * Generate a risk analysis report.
     */
    public Map<String, Object> generateRiskReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();

        report.put("reportType", "RISK");
        report.put("generatedAt", LocalDateTime.now());
        report.put("periodStartDate", startDate);
        report.put("periodEndDate", endDate);

        try {
            report.put("portfolioRiskMetrics", riskAnalysisService.calculatePortfolioRiskMetrics());
            report.put("status", "SUCCESS");
        } catch (Exception e) {
            report.put("status", "ERROR");
            report.put("error", e.getMessage());
        }

        return report;
    }

    /**
     * Generate a transaction history report.
     */
    public Map<String, Object> generateTransactionReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();

        report.put("reportType", "TRANSACTION");
        report.put("generatedAt", LocalDateTime.now());
        report.put("periodStartDate", startDate);
        report.put("periodEndDate", endDate);

        try {
            report.put("transactions", transactionService.getTransactionsByDateRange(
                    startDate.atStartOfDay(),
                    endDate.atTime(23, 59, 59)
            ));
            report.put("status", "SUCCESS");
        } catch (Exception e) {
            report.put("status", "ERROR");
            report.put("error", e.getMessage());
        }

        return report;
    }
}
