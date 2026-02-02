package org.example.devfolio;

import org.example.devfolio.dto.HoldingDTO;
import org.example.devfolio.model.AssetType;
import org.example.devfolio.model.Holding;
import org.example.devfolio.repository.HoldingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for HoldingRepository.
 * Tests the Phase 1 foundation components.
 *
 * Run with: mvn test -Dtest=HoldingRepositoryTest
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Holding Repository Tests")
public class HoldingRepositoryTest {

    @Autowired
    private HoldingRepository holdingRepository;

    private Holding testHolding;

    @BeforeEach
    void setUp() {
        // Create a test holding
        testHolding = Holding.builder()
                .ticker("TEST")
                .assetName("Test Company")
                .assetType(AssetType.STOCK)
                .quantity(new BigDecimal("100.50"))
                .buyPrice(new BigDecimal("50.25"))
                .build();
    }

    @Test
    @DisplayName("Should save a new holding successfully")
    void testSaveHolding() {
        Holding saved = holdingRepository.save(testHolding);

        assertNotNull(saved.getId(), "ID should be auto-generated");
        assertEquals("TEST", saved.getTicker());
        assertEquals("Test Company", saved.getAssetName());
        assertEquals(AssetType.STOCK, saved.getAssetType());
    }

    @Test
    @DisplayName("Should find holding by ticker")
    void testFindByTicker() {
        holdingRepository.save(testHolding);

        Optional<Holding> found = holdingRepository.findByTicker("TEST");

        assertTrue(found.isPresent(), "Holding should be found by ticker");
        assertEquals("Test Company", found.get().getAssetName());
    }

    @Test
    @DisplayName("Should find all holdings by asset type")
    void testFindByAssetType() {
        holdingRepository.save(testHolding);

        Holding bondHolding = Holding.builder()
                .ticker("BOND1")
                .assetName("Test Bond")
                .assetType(AssetType.BOND)
                .quantity(new BigDecimal("50.00"))
                .buyPrice(new BigDecimal("1000.00"))
                .build();
        holdingRepository.save(bondHolding);

        List<Holding> stocks = holdingRepository.findByAssetType(AssetType.STOCK);
        List<Holding> bonds = holdingRepository.findByAssetType(AssetType.BOND);

        assertEquals(1, stocks.size(), "Should find 1 stock holding");
        assertEquals(1, bonds.size(), "Should find 1 bond holding");
    }

    @Test
    @DisplayName("Should search holdings by asset name (case-insensitive)")
    void testFindByAssetNameContainingIgnoreCase() {
        holdingRepository.save(testHolding);

        List<Holding> results = holdingRepository.findByAssetNameContainingIgnoreCase("test");

        assertEquals(1, results.size(), "Should find holding by partial name match");
        assertTrue(results.stream()
                .anyMatch(h -> h.getTicker().equals("TEST")));
    }

    @Test
    @DisplayName("Should check if ticker exists")
    void testExistsByTicker() {
        holdingRepository.save(testHolding);

        boolean exists = holdingRepository.existsByTicker("TEST");
        boolean notExists = holdingRepository.existsByTicker("NOTFOUND");

        assertTrue(exists, "Should confirm ticker exists");
        assertFalse(notExists, "Should confirm ticker does not exist");
    }

    @Test
    @DisplayName("Should update an existing holding")
    void testUpdateHolding() {
        Holding saved = holdingRepository.save(testHolding);

        saved.setQuantity(new BigDecimal("200.75"));
        saved.setBuyPrice(new BigDecimal("55.50"));
        holdingRepository.save(saved);

        Optional<Holding> updated = holdingRepository.findById(saved.getId());
        assertTrue(updated.isPresent());
        assertEquals(new BigDecimal("200.75"), updated.get().getQuantity());
    }

    @Test
    @DisplayName("Should delete a holding")
    void testDeleteHolding() {
        Holding saved = holdingRepository.save(testHolding);
        Long id = saved.getId();

        holdingRepository.deleteById(id);
        Optional<Holding> deleted = holdingRepository.findById(id);

        assertTrue(deleted.isEmpty(), "Holding should be deleted");
    }
}

/**
 * Example usage of Holding entity and DTO
 */
class HoldingExamples {

    /**
     * Example: Create a stock holding
     */
    public static void createStockHolding() {
        Holding applStock = Holding.builder()
                .ticker("AAPL")
                .assetName("Apple Inc.")
                .assetType(AssetType.STOCK)
                .quantity(new BigDecimal("50.25"))
                .buyPrice(new BigDecimal("150.75"))
                .build();

        // This would be saved via repository
        // holdingRepository.save(applStock);
    }

    /**
     * Example: Create a bond holding
     */
    public static void createBondHolding() {
        Holding usTreasury = Holding.builder()
                .ticker("US10Y")
                .assetName("10-Year US Treasury Bond")
                .assetType(AssetType.BOND)
                .quantity(new BigDecimal("100.00"))
                .buyPrice(new BigDecimal("1000.00"))
                .build();
    }

    /**
     * Example: Create and use HoldingDTO
     */
    public static void createHoldingDTO() {
        HoldingDTO holdingDTO = HoldingDTO.builder()
                .ticker("GOOGL")
                .assetName("Alphabet Inc.")
                .assetType(AssetType.STOCK)
                .quantity(new BigDecimal("25.50"))
                .buyPrice(new BigDecimal("2800.50"))
                .build();

        // Calculate total investment
        // BigDecimal totalInvestment = holdingDTO.getTotalInvestment();
        // totalInvestment = 25.50 * 2800.50 = 71,412.75
    }

    /**
     * Example: Query holdings by asset type
     */
    public static void queryHoldingsByType() {
        // List<Holding> stockHoldings = holdingRepository.findByAssetType(AssetType.STOCK);
        // stockHoldings will contain all stock holdings
    }

    /**
     * Example: Search holdings by name
     */
    public static void searchHoldings() {
        // List<Holding> results = holdingRepository.findByAssetNameContainingIgnoreCase("apple");
        // results will contain holdings with "apple" in their name
    }
}
