package org.example.devfolio.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * DTO for comprehensive portfolio analytics.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioAnalyticsDTO {

    private BigDecimal totalPortfolioValue;
    private BigDecimal totalInvested;
    private BigDecimal totalGain;
    private BigDecimal totalGainPercent;
    private BigDecimal annualReturnPercent;
    private BigDecimal ytdReturnPercent;

    // Asset allocation
    private Map<String, BigDecimal> assetAllocation; // assetType -> percentage
    private Map<String, BigDecimal> allocationValue; // assetType -> value

    // Risk metrics
    private BigDecimal portfolioVolatility;
    private BigDecimal portfolioSharpeRatio;
    private BigDecimal portfolioVaR95;
    private BigDecimal portfolioVaR99;

    // Holdings breakdown
    private Integer totalHoldings;
    private List<HoldingValuationDTO> holdings;

    // Performance metrics
    private List<PerformanceMetricsDTO> performanceMetrics;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime calculatedAt;
}
