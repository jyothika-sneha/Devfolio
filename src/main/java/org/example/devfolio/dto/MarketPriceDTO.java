package org.example.devfolio.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object representing current market price data.
 * Received from external market data API.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarketPriceDTO {

    /**
     * Ticker symbol (e.g., AAPL, GOOGL)
     */
    @JsonProperty("ticker")
    private String ticker;

    /**
     * Current market price
     */
    @JsonProperty("price")
    private BigDecimal price;

    /**
     * Price timestamp
     */
    @JsonProperty("timestamp")
    private Long timestamp;

    /**
     * Previous close price (optional)
     */
    @JsonProperty("previousClose")
    private BigDecimal previousClose;

    /**
     * Day's high (optional)
     */
    @JsonProperty("dayHigh")
    private BigDecimal dayHigh;

    /**
     * Day's low (optional)
     */
    @JsonProperty("dayLow")
    private BigDecimal dayLow;

    /**
     * Volume traded (optional)
     */
    @JsonProperty("volume")
    private Long volume;
}
