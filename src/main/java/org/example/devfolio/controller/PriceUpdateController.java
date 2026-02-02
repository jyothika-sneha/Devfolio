package org.example.devfolio.controller;

import org.example.devfolio.dto.ApiResponse;
import org.example.devfolio.dto.PriceHistoryDTO;
import org.example.devfolio.service.PriceUpdateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST Controller for real-time price updates and price history tracking.
 * Provides endpoints for price updates, price history, and simulated price changes.
 */
@RestController
@RequestMapping("/api/prices")
public class PriceUpdateController {

    @Autowired
    private PriceUpdateService priceUpdateService;

    /**
     * Update the current price for a holding.
     * PUT /api/prices/holdings/{holdingId}
     */
    @PutMapping("/holdings/{holdingId}")
    public ResponseEntity<ApiResponse<PriceHistoryDTO>> updatePrice(
            @PathVariable Long holdingId,
            @RequestParam BigDecimal price) {
        PriceHistoryDTO priceHistory = priceUpdateService.updatePrice(holdingId, price);
        ApiResponse<PriceHistoryDTO> response = ApiResponse.<PriceHistoryDTO>builder()
                .status(200)
                .message("Price updated successfully")
                .data(priceHistory)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Get the current price for a holding.
     * GET /api/prices/holdings/{holdingId}/current
     */
    @GetMapping("/holdings/{holdingId}/current")
    public ResponseEntity<ApiResponse<BigDecimal>> getCurrentPrice(@PathVariable Long holdingId) {
        BigDecimal currentPrice = priceUpdateService.getCurrentPrice(holdingId);
        ApiResponse<BigDecimal> response = ApiResponse.<BigDecimal>builder()
                .status(200)
                .message("Current price retrieved successfully")
                .data(currentPrice)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Get the latest price record for a holding.
     * GET /api/prices/holdings/{holdingId}/latest
     */
    @GetMapping("/holdings/{holdingId}/latest")
    public ResponseEntity<ApiResponse<PriceHistoryDTO>> getLatestPrice(@PathVariable Long holdingId) {
        PriceHistoryDTO latestPrice = priceUpdateService.getLatestPrice(holdingId);
        ApiResponse<PriceHistoryDTO> response = ApiResponse.<PriceHistoryDTO>builder()
                .status(200)
                .message("Latest price record retrieved successfully")
                .data(latestPrice)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Get price history for a holding.
     * GET /api/prices/holdings/{holdingId}/history
     */
    @GetMapping("/holdings/{holdingId}/history")
    public ResponseEntity<ApiResponse<List<PriceHistoryDTO>>> getPriceHistory(@PathVariable Long holdingId) {
        List<PriceHistoryDTO> history = priceUpdateService.getPriceHistory(holdingId);
        ApiResponse<List<PriceHistoryDTO>> response = ApiResponse.<List<PriceHistoryDTO>>builder()
                .status(200)
                .message("Price history retrieved successfully")
                .data(history)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Get price history with a limit.
     * GET /api/prices/holdings/{holdingId}/history?limit=30
     */
    @GetMapping("/holdings/{holdingId}/history-limited")
    public ResponseEntity<ApiResponse<List<PriceHistoryDTO>>> getPriceHistoryLimited(
            @PathVariable Long holdingId,
            @RequestParam(defaultValue = "30") int limit) {
        List<PriceHistoryDTO> history = priceUpdateService.getPriceHistoryLimited(holdingId, limit);
        ApiResponse<List<PriceHistoryDTO>> response = ApiResponse.<List<PriceHistoryDTO>>builder()
                .status(200)
                .message("Price history (limited) retrieved successfully")
                .data(history)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.ok(response);
    }

    /**
     * Simulate a price update for a holding (for testing/demo purposes).
     * POST /api/prices/holdings/{holdingId}/simulate
     */
    @PostMapping("/holdings/{holdingId}/simulate")
    public ResponseEntity<ApiResponse<PriceHistoryDTO>> simulatePriceUpdate(@PathVariable Long holdingId) {
        PriceHistoryDTO simulated = priceUpdateService.simulatePriceUpdate(holdingId);
        ApiResponse<PriceHistoryDTO> response = ApiResponse.<PriceHistoryDTO>builder()
                .status(201)
                .message("Price simulated and updated successfully")
                .data(simulated)
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Simulate price updates for all holdings (for testing/demo purposes).
     * POST /api/prices/simulate-all
     */
    @PostMapping("/simulate-all")
    public ResponseEntity<ApiResponse<String>> simulateAllPriceUpdates() {
        priceUpdateService.batchUpdateAllPrices();
        ApiResponse<String> response = ApiResponse.<String>builder()
                .status(201)
                .message("All prices simulated and updated successfully")
                .data("Batch price update completed")
                .timestamp(System.currentTimeMillis())
                .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
