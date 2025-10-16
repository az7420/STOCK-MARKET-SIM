package com.stockmarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;
// ===== TradeRequest.java =====
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TradeRequest {
    @NotBlank(message = "Symbol is required")
    private String symbol;
    
    @NotBlank(message = "Type is required")
    @Pattern(regexp = "buy|sell", flags = Pattern.Flag.CASE_INSENSITIVE, message = "Type must be 'buy' or 'sell'")
    private String type;
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
}
