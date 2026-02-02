package org.example.devfolio.model;

/**
 * Enum representing different types of transactions.
 */
public enum TransactionType {
    BUY("Purchase of security"),
    SELL("Sale of security"),
    DIVIDEND("Dividend payment"),
    ADJUSTMENT("Portfolio adjustment"),
    TRANSFER("Transfer of funds"),
    INTEREST("Interest payment");

    private final String description;

    TransactionType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
