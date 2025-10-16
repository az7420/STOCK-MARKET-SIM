package com.stockmarket.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "stocks")
public class Stock {
    
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String symbol;
    
    private String name;
    
    private Double price;
    
    private Double change;
    
    private List<Double> priceHistory = new ArrayList<>();
    
    @LastModifiedDate
    private LocalDateTime lastUpdated;
    
    public Stock(String symbol, String name, Double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
        this.change = 0.0;
        this.priceHistory = new ArrayList<>();
    }
}