package org.example.devfolio.repository;

import org.example.devfolio.model.RiskMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for RiskMetrics entity.
 */
@Repository
public interface RiskMetricsRepository extends JpaRepository<RiskMetrics, Long> {

    /**
     * Find latest risk metrics for a holding.
     */
    Optional<RiskMetrics> findFirstByHoldingIdOrderByCalculatedAtDesc(Long holdingId);

    /**
     * Find all risk metrics for a holding.
     */
    List<RiskMetrics> findByHoldingIdOrderByCalculatedAtDesc(Long holdingId);

    /**
     * Find portfolio-level risk metrics (null holding_id).
     */
    List<RiskMetrics> findByHoldingIsNullOrderByCalculatedAtDesc();

    /**
     * Find latest portfolio risk metrics.
     */
    Optional<RiskMetrics> findFirstByHoldingIsNullOrderByCalculatedAtDesc();

    /**
     * Find risk metrics within a date range.
     */
    @Query("SELECT rm FROM RiskMetrics rm WHERE rm.calculatedAt >= :startDate AND rm.calculatedAt <= :endDate ORDER BY rm.calculatedAt DESC")
    List<RiskMetrics> findMetricsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find risk metrics for a holding within a date range.
     */
    @Query("SELECT rm FROM RiskMetrics rm WHERE rm.holding.id = :holdingId AND rm.calculatedAt >= :startDate AND rm.calculatedAt <= :endDate ORDER BY rm.calculatedAt DESC")
    List<RiskMetrics> findByHoldingAndDateRange(
            @Param("holdingId") Long holdingId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
