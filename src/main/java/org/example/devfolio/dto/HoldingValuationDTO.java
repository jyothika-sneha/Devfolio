package org.example.devfolio.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Data Transfer Object representing portfolio valuation data.
 * Contains current value and profit/loss calculations for a holding.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HoldingValuationDTO {

    /**
     * Holding ID
     */
    private Long id;

    /**
     * Ticker symbol
     */
    private String ticker;

    /**
     * Asset name
     */
    private String assetName;

    /**
     * Quantity held
     */
    private BigDecimal quantity;

    /**
     * Original buy price per unit
     */
    private BigDecimal buyPrice;

    /**
     * Current market price per unit
     */
    private BigDecimal currentPrice;

    /**
     * Total cost basis (quantity × buyPrice)
     */
    private BigDecimal totalCostBasis;

    /**
     * Current total value (quantity × currentPrice)
     */
    private BigDecimal currentValue;

    /**
     * Unrealized gain/loss in dollars
     */
    private BigDecimal gainLoss;

    /**
     * Gain/loss percentage
     */
    private BigDecimal gainLossPercentage;

    /**
     * Is this a profitable holding
     */
    private Boolean isProfit;

    /**
     * Calculate gain/loss percentage.
     * Formula: (CurrentValue - CostBasis) / CostBasis × 100
     *
     * @return gain/loss percentage
     */
    public BigDecimal calculateGainLossPercentage() {
        if (totalCostBasis == null || totalCostBasis.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return gainLoss.divide(totalCostBasis, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
    }

    /**
     * Determine if holding is profitable.
     *
     * @return true if currentValue > totalCostBasis
     */
    public Boolean isProfit() {
        return currentValue != null && totalCostBasis != null
                && currentValue.compareTo(totalCostBasis) > 0;
    }
}
