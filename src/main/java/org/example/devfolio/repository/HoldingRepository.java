package org.example.devfolio.repository;

import org.example.devfolio.model.AssetType;
import org.example.devfolio.model.Holding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA Repository for Holding entity.
 * Provides CRUD operations and custom query methods for portfolio holdings.
 */
@Repository
public interface HoldingRepository extends JpaRepository<Holding, Long> {

    /**
     * Find a holding by ticker symbol.
     *
     * @param ticker the ticker symbol (e.g., "AAPL", "GOOG")
     * @return Optional containing the holding if found, empty otherwise
     */
    Optional<Holding> findByTicker(String ticker);

    /**
     * Find all holdings of a specific asset type.
     *
     * @param assetType the type of asset (STOCK, BOND, CASH)
     * @return list of holdings matching the asset type
     */
    List<Holding> findByAssetType(AssetType assetType);

    /**
     * Find all holdings by asset name (case-insensitive).
     *
     * @param assetName the name of the asset
     * @return list of holdings matching the asset name
     */
    @Query("SELECT h FROM Holding h WHERE LOWER(h.assetName) LIKE LOWER(CONCAT('%', :assetName, '%'))")
    List<Holding> findByAssetNameContainingIgnoreCase(@Param("assetName") String assetName);

    /**
     * Check if a holding with the given ticker exists.
     *
     * @param ticker the ticker symbol
     * @return true if a holding with this ticker exists, false otherwise
     */
    boolean existsByTicker(String ticker);
}
