package org.example.devfolio.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for performance metrics data transfer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceMetricsDTO {

    private Long id;
    private Long holdingId;
    private String ticker;
    private String assetName;
    private BigDecimal totalReturn;
    private BigDecimal totalReturnPercent;
    private BigDecimal unrealizedGain;
    private BigDecimal realizedGain;
    private BigDecimal annualReturnPercent;
    private BigDecimal ytdReturnPercent;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime calculatedAt;
}
