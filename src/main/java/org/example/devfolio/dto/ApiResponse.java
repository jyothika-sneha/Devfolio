package org.example.devfolio.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Wrapper class for API responses providing consistent response structure.
 * Includes status, message, and optional data payload.
 *
 * @param <T> the type of data in the response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * HTTP status code
     */
    private int status;

    /**
     * Response message
     */
    private String message;

    /**
     * Response data (generic type)
     */
    private T data;

    /**
     * Timestamp when response was generated
     */
    private long timestamp;

    /**
     * Create a success response with data.
     *
     * @param status HTTP status code
     * @param message success message
     * @param data response data
     * @param <T> type of data
     * @return ApiResponse with success details
     */
    public static <T> ApiResponse<T> success(int status, String message, T data) {
        return ApiResponse.<T>builder()
                .status(status)
                .message(message)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * Create a success response without data.
     *
     * @param status HTTP status code
     * @param message success message
     * @param <T> type of data
     * @return ApiResponse with success details
     */
    public static <T> ApiResponse<T> success(int status, String message) {
        return ApiResponse.<T>builder()
                .status(status)
                .message(message)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * Create an error response.
     *
     * @param status HTTP status code
     * @param message error message
     * @param <T> type of data
     * @return ApiResponse with error details
     */
    public static <T> ApiResponse<T> error(int status, String message) {
        return ApiResponse.<T>builder()
                .status(status)
                .message(message)
                .timestamp(System.currentTimeMillis())
                .build();
    }
}
