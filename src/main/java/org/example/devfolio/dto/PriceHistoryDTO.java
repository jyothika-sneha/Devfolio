package org.example.devfolio.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for price history data transfer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceHistoryDTO {

    private Long id;
    private Long holdingId;
    private String ticker;
    private String assetName;
    private BigDecimal currentPrice;
    private BigDecimal previousPrice;
    private BigDecimal priceChange;
    private BigDecimal priceChangePercent;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime priceDate;
}
