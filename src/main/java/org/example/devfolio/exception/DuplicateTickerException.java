package org.example.devfolio.exception;

/**
 * Exception thrown when attempting to create a holding with a ticker that already exists.
 * Typically results in HTTP 409 Conflict response.
 */
public class DuplicateTickerException extends RuntimeException {

    private String ticker;

    /**
     * Constructor with ticker details.
     *
     * @param ticker the ticker symbol that already exists
     */
    public DuplicateTickerException(String ticker) {
        super(String.format("A holding with ticker '%s' already exists", ticker));
        this.ticker = ticker;
    }

    public String getTicker() {
        return ticker;
    }
}
