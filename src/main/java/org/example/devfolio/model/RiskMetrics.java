package org.example.devfolio.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JPA Entity representing risk metrics for a holding or portfolio.
 * Tracks volatility, Value at Risk (VaR), Sharpe ratio, and other risk indicators.
 */
@Entity
@Table(name = "risk_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RiskMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "holding_id")
    private Holding holding;

    @Column(precision = 8, scale = 6)
    private BigDecimal volatility;

    @Column(precision = 8, scale = 6)
    private BigDecimal dailyVolatility;

    @Column(precision = 8, scale = 6)
    private BigDecimal annualVolatility;

    @Column(precision = 19, scale = 4)
    private BigDecimal valueAtRisk95;

    @Column(precision = 19, scale = 4)
    private BigDecimal valueAtRisk99;

    @Column(precision = 8, scale = 4)
    private BigDecimal sharpeRatio;

    @Column(precision = 8, scale = 4)
    private BigDecimal beta;

    @Column(nullable = false)
    private LocalDateTime calculatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
