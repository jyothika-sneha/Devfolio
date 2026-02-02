package org.example.devfolio.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.example.devfolio.dto.ApiResponse;
import org.example.devfolio.dto.HoldingDTO;
import org.example.devfolio.dto.HoldingValuationDTO;
import org.example.devfolio.model.AssetType;
import org.example.devfolio.service.HoldingService;
import org.example.devfolio.service.PortfolioSummary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API Controller for managing portfolio holdings.
 * Provides endpoints for CRUD operations and portfolio queries.
 * Base path: /api/holdings
 */
@RestController
@RequestMapping("/api/holdings")
@CrossOrigin(origins = "*", maxAge = 3600)
public class HoldingController {

    @Autowired
    private HoldingService holdingService;

    // ============= CRUD Operations =============

    /**
     * Create a new holding.
     *
     * @param holdingDTO the holding data
     * @return created holding with 201 status
     */
    @PostMapping
    public ResponseEntity<ApiResponse<HoldingDTO>> createHolding(@Valid @RequestBody HoldingDTO holdingDTO) {
        HoldingDTO created = holdingService.createHolding(holdingDTO);
        ApiResponse<HoldingDTO> response = ApiResponse.success(
                HttpStatus.CREATED.value(),
                "Holding created successfully",
                created
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get all holdings.
     *
     * @return list of all holdings with 200 status
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<HoldingDTO>>> getAllHoldings() {
        List<HoldingDTO> holdings = holdingService.getAllHoldings();
        ApiResponse<List<HoldingDTO>> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "Holdings retrieved successfully",
                holdings
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Get a specific holding by ID.
     *
     * @param id the holding ID
     * @return holding details with 200 status
     */
    @GetMapping("/{id}")
    @Operation(
            summary = "Get holding by ID",
            description = "Retrieve a specific holding by its unique identifier"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Holding retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Holding not found")
    })
    public ResponseEntity<ApiResponse<HoldingDTO>> getHoldingById(
            @Parameter(description = "Holding ID") @PathVariable Long id) {
        HoldingDTO holding = holdingService.getHoldingById(id);
        ApiResponse<HoldingDTO> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "Holding retrieved successfully",
                holding
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Update an existing holding.
     *
     * @param id the holding ID
     * @param holdingDTO the updated holding data
     * @return updated holding with 200 status
     */
    @PutMapping("/{id}")
    @Operation(
            summary = "Update a holding",
            description = "Update an existing portfolio holding with new details"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Holding updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input or validation error"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Holding not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Ticker already exists")
    })
    public ResponseEntity<ApiResponse<HoldingDTO>> updateHolding(
            @Parameter(description = "Holding ID") @PathVariable Long id,
            @Valid @RequestBody HoldingDTO holdingDTO) {
        HoldingDTO updated = holdingService.updateHolding(id, holdingDTO);
        ApiResponse<HoldingDTO> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "Holding updated successfully",
                updated
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Delete a holding.
     *
     * @param id the holding ID
     * @return success message with 204 status
     */
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Delete a holding",
            description = "Remove a portfolio holding by its ID"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Holding deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Holding not found")
    })
    public ResponseEntity<ApiResponse<?>> deleteHolding(
            @Parameter(description = "Holding ID") @PathVariable Long id) {
        holdingService.deleteHolding(id);
        ApiResponse<?> response = ApiResponse.success(
                HttpStatus.NO_CONTENT.value(),
                "Holding deleted successfully"
        );
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(response);
    }

    // ============= Query Endpoints =============

    /**
     * Find a holding by ticker symbol.
     *
     * @param ticker the ticker symbol (e.g., "AAPL")
     * @return holding with matching ticker
     */
    @GetMapping("/ticker/{ticker}")
    @Operation(
            summary = "Find holding by ticker",
            description = "Retrieve a holding by its ticker symbol (e.g., AAPL, GOOGL)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Holding found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Holding with this ticker not found")
    })
    public ResponseEntity<ApiResponse<HoldingDTO>> findByTicker(
            @Parameter(description = "Ticker symbol") @PathVariable String ticker) {
        HoldingDTO holding = holdingService.findByTicker(ticker);
        ApiResponse<HoldingDTO> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "Holding found",
                holding
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Find all holdings by asset type.
     *
     * @param assetType the asset type (STOCK, BOND, or CASH)
     * @return list of holdings of specified type
     */
    @GetMapping("/type/{assetType}")
    @Operation(
            summary = "Find holdings by asset type",
            description = "Retrieve all holdings of a specific type (STOCK, BOND, or CASH)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Holdings retrieved by type")
    })
    public ResponseEntity<ApiResponse<List<HoldingDTO>>> findByAssetType(
            @Parameter(description = "Asset type: STOCK, BOND, or CASH") @PathVariable AssetType assetType) {
        List<HoldingDTO> holdings = holdingService.findByAssetType(assetType);
        ApiResponse<List<HoldingDTO>> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "Holdings retrieved by type",
                holdings
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Search holdings by asset name (case-insensitive, partial match).
     *
     * @param name the asset name to search for
     * @return list of holdings matching the search
     */
    @GetMapping("/search")
    @Operation(
            summary = "Search holdings by name",
            description = "Search for holdings by asset name (case-insensitive, supports partial matches)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Search completed successfully")
    })
    public ResponseEntity<ApiResponse<List<HoldingDTO>>> searchByName(
            @Parameter(description = "Asset name (partial match allowed)") @RequestParam String name) {
        List<HoldingDTO> holdings = holdingService.searchByName(name);
        ApiResponse<List<HoldingDTO>> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "Search completed",
                holdings
        );
        return ResponseEntity.ok(response);
    }

    // ============= Portfolio Statistics =============

    /**
     * Get total portfolio value.
     *
     * @return total portfolio value
     */
    @GetMapping("/stats/portfolio-value")
    public ResponseEntity<ApiResponse<?>> getPortfolioValue() {
        var value = holdingService.getPortfolioValue();
        ApiResponse<?> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "Portfolio value calculated",
                value
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Get count of holdings by asset type.
     *
     * @param assetType the asset type
     * @return count of holdings
     */
    @GetMapping("/stats/count/{assetType}")
    @Operation(
            summary = "Count holdings by asset type",
            description = "Get the count of holdings for a specific asset type (STOCK, BOND, or CASH)"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Count retrieved successfully")
    })
    public ResponseEntity<ApiResponse<?>> countByAssetType(
            @Parameter(description = "Asset type: STOCK, BOND, or CASH") @PathVariable AssetType assetType) {
        long count = holdingService.countByAssetType(assetType);
        ApiResponse<?> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "Count retrieved",
                count
        );
        return ResponseEntity.ok(response);
    }

    // ============= Valuation Endpoints =============

    /**
     * Get valuation details for a specific holding.
     * Includes current market price, total value, and profit/loss.
     *
     * @param id the holding ID
     * @return valuation details with current market price
     */
    @GetMapping("/{id}/valuation")
    @Operation(
            summary = "Get holding valuation",
            description = "Get detailed valuation for a holding including current market price, total value, and profit/loss"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Valuation retrieved successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Holding not found")
    })
    public ResponseEntity<ApiResponse<HoldingValuationDTO>> getHoldingValuation(
            @Parameter(description = "Holding ID") @PathVariable Long id) {
        HoldingValuationDTO valuation = holdingService.getHoldingValuation(id);
        ApiResponse<HoldingValuationDTO> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "Valuation retrieved successfully",
                valuation
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Get valuation for all holdings in the portfolio.
     * Includes current market prices, values, and profit/loss for each holding.
     *
     * @return list of valuations with current market data
     */
    @GetMapping("/valuation/all")
    @Operation(
            summary = "Get all holdings valuations",
            description = "Get valuation details for all holdings with current market prices"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Valuations retrieved successfully")
    })
    public ResponseEntity<ApiResponse<List<HoldingValuationDTO>>> getAllHoldingsValuation() {
        List<HoldingValuationDTO> valuations = holdingService.getAllHoldingsValuation();
        ApiResponse<List<HoldingValuationDTO>> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "All valuations retrieved successfully",
                valuations
        );
        return ResponseEntity.ok(response);
    }

    /**
     * Get portfolio summary with aggregate metrics.
     * Calculates total portfolio value, total gain/loss, and performance metrics.
     *
     * @return portfolio summary with aggregate statistics
     */
    @GetMapping("/valuation/summary")
    @Operation(
            summary = "Get portfolio summary",
            description = "Get aggregate portfolio metrics including total value, gain/loss, and performance"
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Portfolio summary retrieved successfully")
    })
    public ResponseEntity<ApiResponse<PortfolioSummary>> getPortfolioSummary() {
        PortfolioSummary summary = holdingService.calculatePortfolioSummary();
        ApiResponse<PortfolioSummary> response = ApiResponse.success(
                HttpStatus.OK.value(),
                "Portfolio summary calculated successfully",
                summary
        );
        return ResponseEntity.ok(response);
    }
}
