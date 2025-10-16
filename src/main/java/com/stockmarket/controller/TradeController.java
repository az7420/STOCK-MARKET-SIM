package com.stockmarket.controller;

import com.stockmarket.dto.*;
import com.stockmarket.model.Transaction;
import com.stockmarket.model.User;
import com.stockmarket.service.TradeService;
import com.stockmarket.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trade")
public class TradeController {
    
    private final TradeService tradeService;
    private final UserService userService;
    
    public TradeController(TradeService tradeService, UserService userService) {
        this.tradeService = tradeService;
        this.userService = userService;
    }
    
    @PostMapping("/execute")
    public ResponseEntity<?> executeTrade(@Valid @RequestBody TradeRequest request,
                                         Authentication authentication) {
        try {
            String username = authentication.getName();
            
            User updatedUser = tradeService.executeTrade(
                username,
                request.getSymbol(),
                request.getType(),
                request.getQuantity()
            );
            
            TradeResponse response = new TradeResponse(
                true,
                request.getType().equalsIgnoreCase("buy") 
                    ? "Bought " + request.getQuantity() + " " + request.getSymbol()
                    : "Sold " + request.getQuantity() + " " + request.getSymbol(),
                updatedUser.getBalance(),
                updatedUser.getPortfolio()
            );
            
            return ResponseEntity.ok(ApiResponse.success("Trade executed successfully", response));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/history")
    public ResponseEntity<?> getTradeHistory(Authentication authentication) {
        try {
            String username = authentication.getName();
            List<Transaction> transactions = tradeService.getUserTransactions(username);
            return ResponseEntity.ok(ApiResponse.success("History fetched successfully", transactions));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/portfolio")
    public ResponseEntity<?> getPortfolio(Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            UserDataResponse response = new UserDataResponse(
                user.getUsername(),
                user.getBalance(),
                user.getPortfolio()
            );
            
            return ResponseEntity.ok(ApiResponse.success("Portfolio fetched successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/reset")
    public ResponseEntity<?> resetPortfolio(Authentication authentication) {
        try {
            String username = authentication.getName();
            userService.resetUserPortfolio(username);
            
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            UserDataResponse response = new UserDataResponse(
                user.getUsername(),
                user.getBalance(),
                user.getPortfolio()
            );
            
            return ResponseEntity.ok(ApiResponse.success("Portfolio reset successfully", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
}