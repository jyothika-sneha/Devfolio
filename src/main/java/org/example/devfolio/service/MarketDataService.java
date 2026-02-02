package org.example.devfolio.service;

import lombok.extern.slf4j.Slf4j;
import org.example.devfolio.dto.MarketPriceDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

/**
 * Service for fetching live market data from external API.
 * Implements caching with 60-second TTL to minimize API calls.
 */
@Service
@Slf4j
public class MarketDataService {

    private static final String MARKET_DATA_API_URL =
            "https://c4rm9elh30.execute-api.us-east-1.amazonaws.com/default/cachedPriceData?ticker={ticker}";

    private static final long CACHE_TTL_SECONDS = 60;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * Fetch current stock price for a given ticker.
     * Results are cached for 60 seconds to minimize API calls.
     *
     * @param ticker the stock ticker symbol (e.g., "AAPL")
     * @return MarketPriceDTO containing current price and market data
     * @throws RestClientException if API call fails
     */
    @Cacheable(value = "marketPrices", key = "#ticker", unless = "#result == null")
    public MarketPriceDTO getCurrentPrice(String ticker) {
        try {
            log.info("Fetching market data for ticker: {}", ticker);

            MarketPriceDTO priceData = restTemplate.getForObject(
                    MARKET_DATA_API_URL,
                    MarketPriceDTO.class,
                    ticker
            );

            if (priceData != null) {
                log.info("Successfully fetched price for {}: ${}", ticker, priceData.getPrice());
            } else {
                log.warn("No price data returned for ticker: {}", ticker);
            }

            return priceData;

        } catch (RestClientException e) {
            log.error("Error fetching market data for ticker {}: {}", ticker, e.getMessage(), e);
            throw new RuntimeException("Failed to fetch market data for ticker: " + ticker, e);
        }
    }

    /**
     * Get the current price of a stock, with fallback value if API fails.
     *
     * @param ticker the stock ticker
     * @param fallbackPrice price to use if API call fails
     * @return current market price or fallback price
     */
    public BigDecimal getCurrentPriceOrFallback(String ticker, BigDecimal fallbackPrice) {
        try {
            MarketPriceDTO priceData = getCurrentPrice(ticker);
            return priceData != null ? priceData.getPrice() : fallbackPrice;
        } catch (Exception e) {
            log.warn("Using fallback price for ticker {} due to error: {}", ticker, e.getMessage());
            return fallbackPrice;
        }
    }

    /**
     * Validate if a price is reasonably current.
     * Prices older than 1 day are considered stale.
     *
     * @param priceData the market price data to validate
     * @return true if price is current, false if stale
     */
    public boolean isPriceCurrent(MarketPriceDTO priceData) {
        if (priceData == null || priceData.getTimestamp() == null) {
            return false;
        }

        long priceAgeSeconds = (System.currentTimeMillis() - priceData.getTimestamp()) / 1000;
        long maxAgeSeconds = 24 * 60 * 60; // 1 day

        return priceAgeSeconds < maxAgeSeconds;
    }
}
