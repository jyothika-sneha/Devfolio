package org.example.devfolio.service;

import org.example.devfolio.dto.HoldingDTO;
import org.example.devfolio.dto.HoldingValuationDTO;
import org.example.devfolio.dto.MarketPriceDTO;
import org.example.devfolio.exception.DuplicateTickerException;
import org.example.devfolio.exception.InvalidInputException;
import org.example.devfolio.exception.ResourceNotFoundException;
import org.example.devfolio.model.AssetType;
import org.example.devfolio.model.Holding;
import org.example.devfolio.repository.HoldingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for holding management.
 * Contains business logic for creating, reading, updating, and deleting portfolio holdings.
 * Handles validation and exception throwing for API error responses.
 */
@Service
@Transactional
public class HoldingService {

    @Autowired
    private HoldingRepository holdingRepository;

    @Autowired
    private MarketDataService marketDataService;

    /**
     * Create a new holding.
     * Validates that the ticker doesn't already exist.
     *
     * @param holdingDTO the holding data
     * @return created holding DTO
     * @throws DuplicateTickerException if ticker already exists
     * @throws InvalidInputException if input is invalid
     */
    public HoldingDTO createHolding(HoldingDTO holdingDTO) {
        // Validate input
        validateHoldingDTO(holdingDTO);

        // Check for duplicate ticker
        if (holdingRepository.existsByTicker(holdingDTO.getTicker())) {
            throw new DuplicateTickerException(holdingDTO.getTicker());
        }

        // Convert DTO to entity
        Holding holding = convertDTOToEntity(holdingDTO);

        // Save and return
        Holding saved = holdingRepository.save(holding);
        return convertEntityToDTO(saved);
    }

    /**
     * Get a holding by ID.
     *
     * @param id the holding ID
     * @return holding DTO
     * @throws ResourceNotFoundException if holding not found
     */
    public HoldingDTO getHoldingById(Long id) {
        Holding holding = holdingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holding", "id", id));
        return convertEntityToDTO(holding);
    }

    /**
     * Get all holdings.
     *
     * @return list of holding DTOs
     */
    public List<HoldingDTO> getAllHoldings() {
        return holdingRepository.findAll()
                .stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Update an existing holding.
     *
     * @param id the holding ID
     * @param holdingDTO the updated holding data
     * @return updated holding DTO
     * @throws ResourceNotFoundException if holding not found
     * @throws DuplicateTickerException if new ticker already exists
     * @throws InvalidInputException if input is invalid
     */
    public HoldingDTO updateHolding(Long id, HoldingDTO holdingDTO) {
        // Validate input
        validateHoldingDTO(holdingDTO);

        // Find existing holding
        Holding holding = holdingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holding", "id", id));

        // Check if ticker is being changed and if new ticker already exists
        if (!holding.getTicker().equals(holdingDTO.getTicker()) &&
                holdingRepository.existsByTicker(holdingDTO.getTicker())) {
            throw new DuplicateTickerException(holdingDTO.getTicker());
        }

        // Update fields
        holding.setTicker(holdingDTO.getTicker());
        holding.setAssetName(holdingDTO.getAssetName());
        holding.setAssetType(holdingDTO.getAssetType());
        holding.setQuantity(holdingDTO.getQuantity());
        holding.setBuyPrice(holdingDTO.getBuyPrice());

        // Save and return
        Holding updated = holdingRepository.save(holding);
        return convertEntityToDTO(updated);
    }

    /**
     * Delete a holding.
     *
     * @param id the holding ID
     * @throws ResourceNotFoundException if holding not found
     */
    public void deleteHolding(Long id) {
        Holding holding = holdingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holding", "id", id));
        holdingRepository.delete(holding);
    }

    /**
     * Find holdings by ticker.
     *
     * @param ticker the ticker symbol
     * @return holding DTO if found
     * @throws ResourceNotFoundException if holding not found
     */
    public HoldingDTO findByTicker(String ticker) {
        Holding holding = holdingRepository.findByTicker(ticker)
                .orElseThrow(() -> new ResourceNotFoundException("Holding", "ticker", ticker));
        return convertEntityToDTO(holding);
    }

    /**
     * Find all holdings by asset type.
     *
     * @param assetType the asset type (STOCK, BOND, CASH)
     * @return list of holding DTOs
     */
    public List<HoldingDTO> findByAssetType(AssetType assetType) {
        return holdingRepository.findByAssetType(assetType)
                .stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Search holdings by asset name.
     *
     * @param assetName the asset name (partial match, case-insensitive)
     * @return list of holding DTOs
     */
    public List<HoldingDTO> searchByName(String assetName) {
        return holdingRepository.findByAssetNameContainingIgnoreCase(assetName)
                .stream()
                .map(this::convertEntityToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get portfolio statistics.
     *
     * @return portfolio value in BigDecimal
     */
    public BigDecimal getPortfolioValue() {
        return holdingRepository.findAll()
                .stream()
                .map(h -> h.getQuantity().multiply(h.getBuyPrice()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Count holdings by asset type.
     *
     * @param assetType the asset type
     * @return count of holdings
     */
    public long countByAssetType(AssetType assetType) {
        return holdingRepository.findByAssetType(assetType).size();
    }

    // ============= Portfolio Valuation Methods =============

    /**
     * Get valuation details for a single holding with current market price.
     * Calculates current value and profit/loss based on live market data.
     *
     * @param id the holding ID
     * @return HoldingValuationDTO with current valuation metrics
     * @throws ResourceNotFoundException if holding not found
     */
    public HoldingValuationDTO getHoldingValuation(Long id) {
        Holding holding = holdingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holding", "id", id));
        return calculateValuation(holding);
    }

    /**
     * Get valuation for all holdings in the portfolio.
     *
     * @return list of HoldingValuationDTO with valuations for each holding
     */
    public List<HoldingValuationDTO> getAllHoldingsValuation() {
        return holdingRepository.findAll()
                .stream()
                .map(this::calculateValuation)
                .collect(Collectors.toList());
    }

    /**
     * Calculate portfolio statistics including total value and overall performance.
     * Formula: TotalValue = Σ (Quantity × CurrentPrice)
     *
     * @return PortfolioSummary with aggregate portfolio metrics
     */
    public PortfolioSummary calculatePortfolioSummary() {
        List<HoldingValuationDTO> valuations = getAllHoldingsValuation();

        BigDecimal totalCurrentValue = valuations.stream()
                .map(HoldingValuationDTO::getCurrentValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCostBasis = valuations.stream()
                .map(HoldingValuationDTO::getTotalCostBasis)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalGainLoss = totalCurrentValue.subtract(totalCostBasis);

        BigDecimal overallPercentage = totalCostBasis.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : totalGainLoss.divide(totalCostBasis, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        return PortfolioSummary.builder()
                .totalCurrentValue(totalCurrentValue)
                .totalCostBasis(totalCostBasis)
                .totalGainLoss(totalGainLoss)
                .overallPercentage(overallPercentage)
                .holdingCount(valuations.size())
                .profitableHoldings(valuations.stream().filter(HoldingValuationDTO::getIsProfit).count())
                .build();
    }

    // ============= Private Helper Methods =============

    /**
     * Calculate valuation metrics for a single holding.
     *
     * @param holding the holding entity
     * @return HoldingValuationDTO with valuation details
     */
    private HoldingValuationDTO calculateValuation(Holding holding) {
        // Fetch current market price
        MarketPriceDTO marketData = null;
        BigDecimal currentPrice = holding.getBuyPrice(); // Default to buy price if API fails

        try {
            marketData = marketDataService.getCurrentPrice(holding.getTicker());
            if (marketData != null && marketData.getPrice() != null) {
                currentPrice = marketData.getPrice();
            }
        } catch (Exception e) {
            // Silently fall back to buy price if market data unavailable
            // In production, you might want to log this
        }

        // Calculate valuation metrics
        BigDecimal totalCostBasis = holding.getQuantity().multiply(holding.getBuyPrice());
        BigDecimal currentValue = holding.getQuantity().multiply(currentPrice);
        BigDecimal gainLoss = currentValue.subtract(totalCostBasis);
        BigDecimal gainLossPercentage = totalCostBasis.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : gainLoss.divide(totalCostBasis, 4, java.math.RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));

        return HoldingValuationDTO.builder()
                .id(holding.getId())
                .ticker(holding.getTicker())
                .assetName(holding.getAssetName())
                .quantity(holding.getQuantity())
                .buyPrice(holding.getBuyPrice())
                .currentPrice(currentPrice)
                .totalCostBasis(totalCostBasis)
                .currentValue(currentValue)
                .gainLoss(gainLoss)
                .gainLossPercentage(gainLossPercentage)
                .isProfit(currentValue.compareTo(totalCostBasis) > 0)
                .build();
    }

    // ============= Existing Helper Methods =============

    /**
     * Validate HoldingDTO input.
     *
     * @param holdingDTO the DTO to validate
     * @throws InvalidInputException if validation fails
     */
    private void validateHoldingDTO(HoldingDTO holdingDTO) {
        if (holdingDTO.getTicker() == null || holdingDTO.getTicker().isBlank()) {
            throw new InvalidInputException("ticker", "cannot be null or empty");
        }

        if (holdingDTO.getAssetName() == null || holdingDTO.getAssetName().isBlank()) {
            throw new InvalidInputException("assetName", "cannot be null or empty");
        }

        if (holdingDTO.getAssetType() == null) {
            throw new InvalidInputException("assetType", "cannot be null");
        }

        if (holdingDTO.getQuantity() == null || holdingDTO.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException("quantity", "must be greater than 0");
        }

        if (holdingDTO.getBuyPrice() == null || holdingDTO.getBuyPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException("buyPrice", "must be greater than 0");
        }
    }

    /**
     * Convert Holding entity to HoldingDTO.
     *
     * @param holding the entity
     * @return the DTO
     */
    private HoldingDTO convertEntityToDTO(Holding holding) {
        return HoldingDTO.builder()
                .id(holding.getId())
                .ticker(holding.getTicker())
                .assetName(holding.getAssetName())
                .assetType(holding.getAssetType())
                .quantity(holding.getQuantity())
                .buyPrice(holding.getBuyPrice())
                .build();
    }

    /**
     * Convert HoldingDTO to Holding entity.
     *
     * @param holdingDTO the DTO
     * @return the entity
     */
    private Holding convertDTOToEntity(HoldingDTO holdingDTO) {
        return Holding.builder()
                .ticker(holdingDTO.getTicker())
                .assetName(holdingDTO.getAssetName())
                .assetType(holdingDTO.getAssetType())
                .quantity(holdingDTO.getQuantity())
                .buyPrice(holdingDTO.getBuyPrice())
                .build();
    }
}
