package org.example.devfolio.service;

import org.example.devfolio.dto.PriceHistoryDTO;
import org.example.devfolio.model.PriceHistory;
import org.example.devfolio.model.Holding;
import org.example.devfolio.repository.PriceHistoryRepository;
import org.example.devfolio.repository.HoldingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for real-time price updates and price history tracking.
 */
@Service
@Transactional
public class PriceUpdateService {

    @Autowired
    private PriceHistoryRepository priceHistoryRepository;

    @Autowired
    private HoldingRepository holdingRepository;

    /**
     * Update the current price for a holding and track price history.
     */
    public PriceHistoryDTO updatePrice(Long holdingId, BigDecimal newPrice) {
        Holding holding = holdingRepository.findById(holdingId)
                .orElseThrow(() -> new RuntimeException("Holding not found"));

        // Get previous price if available
        PriceHistory previousPriceRecord = priceHistoryRepository.findFirstByHoldingIdOrderByPriceDateDesc(holdingId)
                .orElse(null);

        BigDecimal previousPrice = previousPriceRecord != null ? previousPriceRecord.getCurrentPrice() : holding.getBuyPrice();
        BigDecimal priceChange = newPrice.subtract(previousPrice);
        BigDecimal priceChangePercent = priceChange.divide(previousPrice, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        // Create price history record
        PriceHistory priceHistory = PriceHistory.builder()
                .holding(holding)
                .currentPrice(newPrice)
                .priceDate(LocalDateTime.now())
                .priceChange(priceChange)
                .priceChangePercent(priceChangePercent)
                .build();

        PriceHistory saved = priceHistoryRepository.save(priceHistory);
        return convertEntityToDTO(saved);
    }

    /**
     * Get the current price for a holding.
     */
    public BigDecimal getCurrentPrice(Long holdingId) {
        return priceHistoryRepository.findFirstByHoldingIdOrderByPriceDateDesc(holdingId)
                .map(PriceHistory::getCurrentPrice)
                .orElseGet(() -> {
                    Holding holding = holdingRepository.findById(holdingId)
                            .orElseThrow(() -> new RuntimeException("Holding not found"));
                    return holding.getBuyPrice(); // Default to buy price if no price history
                });
    }

    /**
     * Get price history for a holding.
     */
    public List<PriceHistoryDTO> getPriceHistory(Long holdingId) {
        Holding holding = holdingRepository.findById(holdingId)
                .orElseThrow(() -> new RuntimeException("Holding not found"));

        return priceHistoryRepository.findByHoldingIdOrderByPriceDateDesc(holdingId)
                .stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get price history with a limit.
     */
    public List<PriceHistoryDTO> getPriceHistoryLimited(Long holdingId, int limit) {
        return getPriceHistory(holdingId).stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * Get the latest price record for a holding.
     */
    public PriceHistoryDTO getLatestPrice(Long holdingId) {
        return priceHistoryRepository.findFirstByHoldingIdOrderByPriceDateDesc(holdingId)
                .map(this::convertEntityToDTO)
                .orElseThrow(() -> new RuntimeException("No price history found for holding"));
    }

    /**
     * Simulate real-time price updates (for testing and demo purposes).
     */
    public PriceHistoryDTO simulatePriceUpdate(Long holdingId) {
        Holding holding = holdingRepository.findById(holdingId)
                .orElseThrow(() -> new RuntimeException("Holding not found"));

        // Get current price
        BigDecimal currentPrice = getCurrentPrice(holdingId);

        // Simulate price change (random fluctuation between -2% and +2%)
        double change = (Math.random() - 0.5) * 0.04; // -2% to +2%
        BigDecimal newPrice = currentPrice.multiply(BigDecimal.valueOf(1 + change))
                .setScale(4, RoundingMode.HALF_UP);

        // Update price
        return updatePrice(holdingId, newPrice);
    }

    /**
     * Batch update prices for all holdings (simulated).
     */
    public void batchUpdateAllPrices() {
        List<Holding> holdings = holdingRepository.findAll();
        for (Holding holding : holdings) {
            simulatePriceUpdate(holding.getId());
        }
    }

    /**
     * Convert entity to DTO.
     */
    private PriceHistoryDTO convertEntityToDTO(PriceHistory priceHistory) {
        Holding holding = priceHistory.getHolding();
        return PriceHistoryDTO.builder()
                .id(priceHistory.getId())
                .holdingId(holding.getId())
                .ticker(holding.getTicker())
                .assetName(holding.getAssetName())
                .currentPrice(priceHistory.getCurrentPrice())
                .priceChange(priceHistory.getPriceChange())
                .priceChangePercent(priceHistory.getPriceChangePercent())
                .priceDate(priceHistory.getPriceDate())
                .build();
    }
}
