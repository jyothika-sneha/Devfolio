package org.example.devfolio.repository;

import org.example.devfolio.model.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for PriceHistory entity.
 */
@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {

    /**
     * Find all price history for a holding, ordered by date descending.
     */
    List<PriceHistory> findByHoldingIdOrderByPriceDateDesc(Long holdingId);

    /**
     * Find the latest price for a holding.
     */
    Optional<PriceHistory> findFirstByHoldingIdOrderByPriceDateDesc(Long holdingId);

    /**
     * Find price history within a date range for a holding.
     */
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.holding.id = :holdingId AND ph.priceDate >= :startDate AND ph.priceDate <= :endDate ORDER BY ph.priceDate DESC")
    List<PriceHistory> findPriceHistoryByDateRange(
            @Param("holdingId") Long holdingId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Delete old price history entries (older than specified date).
     */
    @Query("DELETE FROM PriceHistory ph WHERE ph.priceDate < :cutoffDate")
    void deleteOldPriceHistory(@Param("cutoffDate") LocalDateTime cutoffDate);
}
