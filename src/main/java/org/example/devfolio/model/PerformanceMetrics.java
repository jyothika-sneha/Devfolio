package org.example.devfolio.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JPA Entity representing performance metrics for a holding.
 * Tracks returns, gains, and performance indicators.
 */
@Entity
@Table(name = "performance_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "holding_id", nullable = false)
    private Holding holding;

    @Column(precision = 19, scale = 4)
    private BigDecimal totalReturn;

    @Column(precision = 8, scale = 4)
    private BigDecimal totalReturnPercent;

    @Column(precision = 19, scale = 4)
    private BigDecimal unrealizedGain;

    @Column(precision = 19, scale = 4)
    private BigDecimal realizedGain;

    @Column(precision = 8, scale = 4)
    private BigDecimal annualReturnPercent;

    @Column(precision = 8, scale = 4)
    private BigDecimal ytdReturnPercent;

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
