package com.stockmarket.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "transactions")
public class Transaction {
    
    @Id
    private String id;
    
    private String userId;
    
    private String username;
    
    private String symbol;
    
    private String type; // BUY or SELL
    
    private Integer quantity;
    
    private Double price;
    
    private Double totalAmount;
    
    @CreatedDate
    private LocalDateTime timestamp;
}