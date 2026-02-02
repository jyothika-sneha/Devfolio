package org.example.devfolio.exception;

/**
 * Exception thrown when input validation fails for a holding.
 * Typically results in HTTP 400 Bad Request response.
 */
public class InvalidInputException extends RuntimeException {

    private String fieldName;
    private String reason;

    /**
     * Constructor with field details.
     *
     * @param fieldName the name of the invalid field
     * @param reason the reason why the field is invalid
     */
    public InvalidInputException(String fieldName, String reason) {
        super(String.format("Invalid input for field '%s': %s", fieldName, reason));
        this.fieldName = fieldName;
        this.reason = reason;
    }

    /**
     * Constructor with custom message.
     *
     * @param message the error message
     */
    public InvalidInputException(String message) {
        super(message);
    }

    public String getFieldName() {
        return fieldName;
    }

    public String getReason() {
        return reason;
    }
}
