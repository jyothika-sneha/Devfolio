package org.example.devfolio.service;

import org.example.devfolio.dto.RiskAnalysisDTO;
import org.example.devfolio.model.RiskMetrics;
import org.example.devfolio.model.Holding;
import org.example.devfolio.model.PriceHistory;
import org.example.devfolio.repository.RiskMetricsRepository;
import org.example.devfolio.repository.PriceHistoryRepository;
import org.example.devfolio.repository.HoldingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for risk analysis.
 * Calculates volatility, Value at Risk (VaR), Sharpe ratio, and other risk metrics.
 */
@Service
@Transactional
public class RiskAnalysisService {

    @Autowired
    private RiskMetricsRepository riskMetricsRepository;

    @Autowired
    private PriceHistoryRepository priceHistoryRepository;

    @Autowired
    private HoldingRepository holdingRepository;

    private static final BigDecimal RISK_FREE_RATE = BigDecimal.valueOf(0.04); // 4% annual risk-free rate
    private static final int TRADING_DAYS_PER_YEAR = 252;

    /**
     * Calculate risk metrics for a holding.
     */
    public RiskAnalysisDTO calculateRiskMetrics(Long holdingId) {
        Holding holding = holdingRepository.findById(holdingId)
                .orElseThrow(() -> new RuntimeException("Holding not found"));

        // Get price history
        List<PriceHistory> priceHistory = priceHistoryRepository.findByHoldingIdOrderByPriceDateDesc(holdingId);

        if (priceHistory.size() < 2) {
            throw new RuntimeException("Insufficient price history for risk calculation");
        }

        // Calculate daily returns
        List<BigDecimal> dailyReturns = calculateDailyReturns(priceHistory);

        // Calculate volatility metrics
        BigDecimal dailyVolatility = calculateVolatility(dailyReturns);
        BigDecimal annualVolatility = dailyVolatility.multiply(BigDecimal.valueOf(Math.sqrt(TRADING_DAYS_PER_YEAR)));

        // Calculate Value at Risk (VaR)
        BigDecimal currentPrice = priceHistory.get(0).getCurrentPrice();
        BigDecimal var95 = calculateValueAtRisk(currentPrice, dailyVolatility, 1.645); // 95% confidence
        BigDecimal var99 = calculateValueAtRisk(currentPrice, dailyVolatility, 2.326); // 99% confidence

        // Calculate Sharpe Ratio (simplified)
        BigDecimal sharpeRatio = calculateSharpeRatio(dailyReturns, dailyVolatility);

        // Estimate Beta (simplified - would need benchmark data)
        BigDecimal beta = BigDecimal.valueOf(1.0); // Default to 1.0

        // Create risk metrics entity
        RiskMetrics metrics = RiskMetrics.builder()
                .holding(holding)
                .volatility(dailyVolatility)
                .dailyVolatility(dailyVolatility)
                .annualVolatility(annualVolatility)
                .valueAtRisk95(var95)
                .valueAtRisk99(var99)
                .sharpeRatio(sharpeRatio)
                .beta(beta)
                .calculatedAt(LocalDateTime.now())
                .build();

        RiskMetrics saved = riskMetricsRepository.save(metrics);
        return convertEntityToDTO(saved);
    }

    /**
     * Get latest risk metrics for a holding.
     */
    public RiskAnalysisDTO getLatestRiskMetrics(Long holdingId) {
        return riskMetricsRepository.findFirstByHoldingIdOrderByCalculatedAtDesc(holdingId)
                .map(this::convertEntityToDTO)
                .orElseThrow(() -> new RuntimeException("No risk metrics found for holding"));
    }

    /**
     * Calculate portfolio-level risk metrics.
     */
    public RiskAnalysisDTO calculatePortfolioRiskMetrics() {
        // Get all holdings
        List<Holding> holdings = holdingRepository.findAll();

        if (holdings.isEmpty()) {
            throw new RuntimeException("No holdings found");
        }

        // Aggregate risk metrics (simplified - would need correlation matrix for more accurate calculation)
        BigDecimal portfolioVolatility = BigDecimal.ZERO;
        BigDecimal portfolioVar95 = BigDecimal.ZERO;
        BigDecimal portfolioVar99 = BigDecimal.ZERO;

        for (Holding holding : holdings) {
            RiskMetrics metrics = riskMetricsRepository.findFirstByHoldingIdOrderByCalculatedAtDesc(holding.getId())
                    .orElse(null);

            if (metrics != null) {
                portfolioVolatility = portfolioVolatility.add(metrics.getAnnualVolatility());
                portfolioVar95 = portfolioVar95.add(metrics.getValueAtRisk95());
                portfolioVar99 = portfolioVar99.add(metrics.getValueAtRisk99());
            }
        }

        // Average portfolio metrics
        BigDecimal holdingCount = BigDecimal.valueOf(holdings.size());
        portfolioVolatility = portfolioVolatility.divide(holdingCount, 6, RoundingMode.HALF_UP);
        portfolioVar95 = portfolioVar95.divide(holdingCount, 4, RoundingMode.HALF_UP);
        portfolioVar99 = portfolioVar99.divide(holdingCount, 4, RoundingMode.HALF_UP);

        // Create portfolio risk metrics
        RiskMetrics metrics = RiskMetrics.builder()
                .holding(null) // Portfolio-level
                .volatility(portfolioVolatility)
                .dailyVolatility(portfolioVolatility.divide(BigDecimal.valueOf(Math.sqrt(TRADING_DAYS_PER_YEAR)), 6, RoundingMode.HALF_UP))
                .annualVolatility(portfolioVolatility)
                .valueAtRisk95(portfolioVar95)
                .valueAtRisk99(portfolioVar99)
                .sharpeRatio(calculateSharpeRatio(new ArrayList<>(), portfolioVolatility))
                .beta(BigDecimal.ONE)
                .calculatedAt(LocalDateTime.now())
                .build();

        RiskMetrics saved = riskMetricsRepository.save(metrics);
        return convertEntityToDTO(saved);
    }

    /**
     * Calculate daily returns from price history.
     */
    private List<BigDecimal> calculateDailyReturns(List<PriceHistory> priceHistory) {
        List<BigDecimal> returns = new ArrayList<>();

        for (int i = 0; i < priceHistory.size() - 1; i++) {
            BigDecimal currentPrice = priceHistory.get(i).getCurrentPrice();
            BigDecimal previousPrice = priceHistory.get(i + 1).getCurrentPrice();

            BigDecimal dailyReturn = currentPrice.subtract(previousPrice)
                    .divide(previousPrice, 6, RoundingMode.HALF_UP);
            returns.add(dailyReturn);
        }

        return returns;
    }

    /**
     * Calculate volatility (standard deviation of returns).
     */
    private BigDecimal calculateVolatility(List<BigDecimal> returns) {
        if (returns.size() < 2) {
            return BigDecimal.ZERO;
        }

        // Calculate mean return
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal r : returns) {
            sum = sum.add(r);
        }
        BigDecimal mean = sum.divide(BigDecimal.valueOf(returns.size()), 6, RoundingMode.HALF_UP);

        // Calculate variance
        BigDecimal variance = BigDecimal.ZERO;
        for (BigDecimal r : returns) {
            BigDecimal deviation = r.subtract(mean);
            variance = variance.add(deviation.multiply(deviation));
        }
        variance = variance.divide(BigDecimal.valueOf(returns.size() - 1), 6, RoundingMode.HALF_UP);

        // Calculate standard deviation (volatility)
        return BigDecimal.valueOf(Math.sqrt(variance.doubleValue()));
    }

    /**
     * Calculate Value at Risk (VaR).
     */
    private BigDecimal calculateValueAtRisk(BigDecimal currentPrice, BigDecimal dailyVolatility, double zScore) {
        // VaR = Price * Z-score * Daily Volatility
        return currentPrice.multiply(BigDecimal.valueOf(zScore))
                .multiply(dailyVolatility)
                .setScale(4, RoundingMode.HALF_UP);
    }

    /**
     * Calculate Sharpe Ratio.
     */
    private BigDecimal calculateSharpeRatio(List<BigDecimal> returns, BigDecimal volatility) {
        if (volatility.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        // Mean daily return
        BigDecimal meanReturn = BigDecimal.ZERO;
        if (!returns.isEmpty()) {
            BigDecimal sum = returns.stream()
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            meanReturn = sum.divide(BigDecimal.valueOf(returns.size()), 6, RoundingMode.HALF_UP);
        }

        // Annualized risk-free rate
        BigDecimal dailyRiskFreeRate = RISK_FREE_RATE.divide(BigDecimal.valueOf(TRADING_DAYS_PER_YEAR), 6, RoundingMode.HALF_UP);

        // Sharpe Ratio = (Mean Return - Risk-free Rate) / Volatility
        BigDecimal excessReturn = meanReturn.subtract(dailyRiskFreeRate);
        return excessReturn.divide(volatility, 4, RoundingMode.HALF_UP);
    }

    /**
     * Determine risk level based on volatility.
     */
    private String determineRiskLevel(BigDecimal volatility) {
        if (volatility.compareTo(BigDecimal.valueOf(0.1)) < 0) {
            return "LOW";
        } else if (volatility.compareTo(BigDecimal.valueOf(0.3)) < 0) {
            return "MEDIUM";
        } else {
            return "HIGH";
        }
    }

    /**
     * Convert entity to DTO.
     */
    private RiskAnalysisDTO convertEntityToDTO(RiskMetrics metrics) {
        Holding holding = metrics.getHolding();
        String riskLevel = determineRiskLevel(metrics.getAnnualVolatility());

        return RiskAnalysisDTO.builder()
                .id(metrics.getId())
                .holdingId(holding != null ? holding.getId() : null)
                .ticker(holding != null ? holding.getTicker() : "PORTFOLIO")
                .assetName(holding != null ? holding.getAssetName() : "Portfolio")
                .volatility(metrics.getVolatility())
                .dailyVolatility(metrics.getDailyVolatility())
                .annualVolatility(metrics.getAnnualVolatility())
                .valueAtRisk95(metrics.getValueAtRisk95())
                .valueAtRisk99(metrics.getValueAtRisk99())
                .sharpeRatio(metrics.getSharpeRatio())
                .beta(metrics.getBeta())
                .riskLevel(riskLevel)
                .calculatedAt(metrics.getCalculatedAt())
                .build();
    }
}
