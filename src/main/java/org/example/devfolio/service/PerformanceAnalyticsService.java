package org.example.devfolio.service;

import org.example.devfolio.dto.PerformanceMetricsDTO;
import org.example.devfolio.dto.PortfolioAnalyticsDTO;
import org.example.devfolio.model.PerformanceMetrics;
import org.example.devfolio.model.Holding;
import org.example.devfolio.model.AssetType;
import org.example.devfolio.repository.PerformanceMetricsRepository;
import org.example.devfolio.repository.HoldingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service layer for portfolio performance analytics.
 * Calculates returns, performance metrics, and portfolio analysis.
 */
@Service
@Transactional
public class PerformanceAnalyticsService {

    @Autowired
    private PerformanceMetricsRepository performanceMetricsRepository;

    @Autowired
    private HoldingRepository holdingRepository;

    @Autowired
    private PriceUpdateService priceUpdateService;

    /**
     * Calculate performance metrics for a holding.
     */
    public PerformanceMetricsDTO calculatePerformanceMetrics(Long holdingId) {
        Holding holding = holdingRepository.findById(holdingId)
                .orElseThrow(() -> new RuntimeException("Holding not found"));

        // Get current price
        BigDecimal currentPrice = priceUpdateService.getCurrentPrice(holdingId);

        // Calculate gains
        BigDecimal totalInvested = holding.getQuantity().multiply(holding.getBuyPrice());
        BigDecimal currentValue = holding.getQuantity().multiply(currentPrice);
        BigDecimal unrealizedGain = currentValue.subtract(totalInvested);
        BigDecimal gainPercent = unrealizedGain.divide(totalInvested, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        // Estimate annual and YTD returns (simplified)
        BigDecimal annualReturnPercent = gainPercent; // Can be enhanced with time-weighted calculations
        BigDecimal ytdReturnPercent = estimateYTDReturn(holding);

        // Create performance metrics entity
        PerformanceMetrics metrics = PerformanceMetrics.builder()
                .holding(holding)
                .totalReturn(unrealizedGain)
                .totalReturnPercent(gainPercent)
                .unrealizedGain(unrealizedGain)
                .realizedGain(BigDecimal.ZERO) // Can be enhanced with transaction history
                .annualReturnPercent(annualReturnPercent)
                .ytdReturnPercent(ytdReturnPercent)
                .calculatedAt(LocalDateTime.now())
                .build();

        PerformanceMetrics saved = performanceMetricsRepository.save(metrics);
        return convertEntityToDTO(saved);
    }

    /**
     * Get latest performance metrics for a holding.
     */
    public PerformanceMetricsDTO getLatestPerformanceMetrics(Long holdingId) {
        return performanceMetricsRepository.findFirstByHoldingIdOrderByCalculatedAtDesc(holdingId)
                .map(this::convertEntityToDTO)
                .orElseThrow(() -> new RuntimeException("No performance metrics found for holding"));
    }

    /**
     * Calculate comprehensive portfolio analytics.
     */
    public PortfolioAnalyticsDTO calculatePortfolioAnalytics() {
        List<Holding> holdings = holdingRepository.findAll();

        if (holdings.isEmpty()) {
            throw new RuntimeException("No holdings found");
        }

        // Calculate portfolio totals
        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal currentValue = BigDecimal.ZERO;
        Map<String, BigDecimal> assetAllocation = new HashMap<>();
        Map<String, BigDecimal> allocationValue = new HashMap<>();

        for (Holding holding : holdings) {
            BigDecimal price = priceUpdateService.getCurrentPrice(holding.getId());
            BigDecimal value = holding.getQuantity().multiply(price);
            BigDecimal invested = holding.getQuantity().multiply(holding.getBuyPrice());

            currentValue = currentValue.add(value);
            totalInvested = totalInvested.add(invested);

            // Track asset allocation
            String assetType = holding.getAssetType().name();
            allocationValue.merge(assetType, value, BigDecimal::add);
        }

        // Calculate allocation percentages
        for (Map.Entry<String, BigDecimal> entry : allocationValue.entrySet()) {
            BigDecimal percent = entry.getValue().divide(currentValue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            assetAllocation.put(entry.getKey(), percent);
        }

        // Calculate gains
        BigDecimal totalGain = currentValue.subtract(totalInvested);
        BigDecimal totalGainPercent = totalGain.divide(totalInvested, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        return PortfolioAnalyticsDTO.builder()
                .totalPortfolioValue(currentValue)
                .totalInvested(totalInvested)
                .totalGain(totalGain)
                .totalGainPercent(totalGainPercent)
                .assetAllocation(assetAllocation)
                .allocationValue(allocationValue)
                .totalHoldings(holdings.size())
                .calculatedAt(LocalDateTime.now())
                .build();
    }

    /**
     * Estimate YTD return (simplified).
     */
    private BigDecimal estimateYTDReturn(Holding holding) {
        // Simplified YTD calculation - can be enhanced with transaction history
        LocalDateTime ytdStart = YearMonth.now().atDay(1).atStartOfDay();

        List<PerformanceMetrics> ytdMetrics = performanceMetricsRepository.findByHoldingAndDateRange(
                holding.getId(), ytdStart, LocalDateTime.now());

        if (ytdMetrics.isEmpty()) {
            return BigDecimal.ZERO;
        }

        // Return latest YTD metric
        return ytdMetrics.get(0).getYtdReturnPercent();
    }

    /**
     * Convert entity to DTO.
     */
    private PerformanceMetricsDTO convertEntityToDTO(PerformanceMetrics metrics) {
        Holding holding = metrics.getHolding();
        return PerformanceMetricsDTO.builder()
                .id(metrics.getId())
                .holdingId(holding.getId())
                .ticker(holding.getTicker())
                .assetName(holding.getAssetName())
                .totalReturn(metrics.getTotalReturn())
                .totalReturnPercent(metrics.getTotalReturnPercent())
                .unrealizedGain(metrics.getUnrealizedGain())
                .realizedGain(metrics.getRealizedGain())
                .annualReturnPercent(metrics.getAnnualReturnPercent())
                .ytdReturnPercent(metrics.getYtdReturnPercent())
                .calculatedAt(metrics.getCalculatedAt())
                .build();
    }
}
