package com.stockmarket.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.*;
// ===== UserDataResponse.java =====
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDataResponse {
    private String username;
    private Double balance;
    private Object portfolio;
}