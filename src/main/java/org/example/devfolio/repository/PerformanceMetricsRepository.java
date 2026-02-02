package org.example.devfolio.repository;

import org.example.devfolio.model.PerformanceMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for PerformanceMetrics entity.
 */
@Repository
public interface PerformanceMetricsRepository extends JpaRepository<PerformanceMetrics, Long> {

    /**
     * Find latest performance metrics for a holding.
     */
    Optional<PerformanceMetrics> findFirstByHoldingIdOrderByCalculatedAtDesc(Long holdingId);

    /**
     * Find all performance metrics for a holding ordered by date.
     */
    List<PerformanceMetrics> findByHoldingIdOrderByCalculatedAtDesc(Long holdingId);

    /**
     * Find performance metrics within a date range.
     */
    @Query("SELECT pm FROM PerformanceMetrics pm WHERE pm.calculatedAt >= :startDate AND pm.calculatedAt <= :endDate ORDER BY pm.calculatedAt DESC")
    List<PerformanceMetrics> findMetricsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find all performance metrics for a holding within a date range.
     */
    @Query("SELECT pm FROM PerformanceMetrics pm WHERE pm.holding.id = :holdingId AND pm.calculatedAt >= :startDate AND pm.calculatedAt <= :endDate ORDER BY pm.calculatedAt DESC")
    List<PerformanceMetrics> findByHoldingAndDateRange(
            @Param("holdingId") Long holdingId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Get all performance metrics for portfolio overview.
     */
    List<PerformanceMetrics> findAllByOrderByCalculatedAtDesc();
}
