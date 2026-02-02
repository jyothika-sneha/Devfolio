package org.example.devfolio.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for risk analysis metrics data transfer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskAnalysisDTO {

    private Long id;
    private Long holdingId;
    private String ticker;
    private String assetName;
    private BigDecimal volatility;
    private BigDecimal dailyVolatility;
    private BigDecimal annualVolatility;
    private BigDecimal valueAtRisk95; // 95% confidence level
    private BigDecimal valueAtRisk99; // 99% confidence level
    private BigDecimal sharpeRatio;
    private BigDecimal beta; // Market sensitivity
    private String riskLevel; // LOW, MEDIUM, HIGH

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime calculatedAt;
}
