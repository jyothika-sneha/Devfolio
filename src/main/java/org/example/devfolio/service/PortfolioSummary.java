package org.example.devfolio.service;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Portfolio summary containing aggregate metrics for the entire portfolio.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioSummary {

    /**
     * Total current value of portfolio (Σ quantity × currentPrice)
     */
    private BigDecimal totalCurrentValue;

    /**
     * Total cost basis (Σ quantity × buyPrice)
     */
    private BigDecimal totalCostBasis;

    /**
     * Total unrealized gain/loss in dollars
     */
    private BigDecimal totalGainLoss;

    /**
     * Overall portfolio gain/loss percentage
     */
    private BigDecimal overallPercentage;

    /**
     * Number of holdings in portfolio
     */
    private int holdingCount;

    /**
     * Number of profitable holdings
     */
    private long profitableHoldings;
}
