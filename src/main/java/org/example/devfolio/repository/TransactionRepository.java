package org.example.devfolio.repository;

import org.example.devfolio.model.Transaction;
import org.example.devfolio.model.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA Repository for Transaction entity.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Find all transactions for a specific holding.
     */
    Page<Transaction> findByHoldingId(Long holdingId, Pageable pageable);

    /**
     * Find all transactions for a holding with pagination.
     */
    List<Transaction> findByHoldingIdOrderByTransactionDateDesc(Long holdingId);

    /**
     * Find transactions by type.
     */
    List<Transaction> findByTransactionType(TransactionType transactionType);

    /**
     * Find transactions within a date range.
     */
    @Query("SELECT t FROM Transaction t WHERE t.transactionDate >= :startDate AND t.transactionDate <= :endDate ORDER BY t.transactionDate DESC")
    List<Transaction> findTransactionsByDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find transactions for a holding within a date range.
     */
    @Query("SELECT t FROM Transaction t WHERE t.holding.id = :holdingId AND t.transactionDate >= :startDate AND t.transactionDate <= :endDate ORDER BY t.transactionDate DESC")
    List<Transaction> findTransactionsByHoldingAndDateRange(
            @Param("holdingId") Long holdingId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    /**
     * Count transactions by type.
     */
    Long countByTransactionType(TransactionType transactionType);

    /**
     * Find all transactions paginated.
     */
    Page<Transaction> findAllByOrderByTransactionDateDesc(Pageable pageable);
}
