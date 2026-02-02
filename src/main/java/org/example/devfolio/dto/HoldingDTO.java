package org.example.devfolio.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.devfolio.model.AssetType;

import java.math.BigDecimal;

/**
 * Data Transfer Object for Holding entity.
 * Used for API requests and responses to avoid exposing the database entity directly.
 * This DTO separates the API contract from the internal data model.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HoldingDTO {

    private Long id;

    @NotBlank(message = "Ticker symbol is required")
    private String ticker;

    @NotBlank(message = "Asset name is required")
    private String assetName;

    @NotNull(message = "Asset type is required")
    private AssetType assetType;

    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Quantity must be greater than 0")
    private BigDecimal quantity;

    @NotNull(message = "Buy price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Buy price must be greater than 0")
    private BigDecimal buyPrice;

    /**
     * Calculates the total investment value for this holding.
     *
     * @return total investment = quantity * buyPrice
     */
    public BigDecimal getTotalInvestment() {
        if (quantity != null && buyPrice != null) {
            return quantity.multiply(buyPrice);
        }
        return BigDecimal.ZERO;
    }
}
