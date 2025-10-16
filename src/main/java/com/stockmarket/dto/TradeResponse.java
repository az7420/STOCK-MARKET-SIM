package com.stockmarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;
// ===== TradeResponse.java =====
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TradeResponse {
    private boolean success;
    private String message;
    private Double newBalance;
    private Object portfolio;
}