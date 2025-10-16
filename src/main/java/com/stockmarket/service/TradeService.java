package com.stockmarket.service;

import com.stockmarket.model.Stock;
import com.stockmarket.model.Transaction;
import com.stockmarket.model.User;
import com.stockmarket.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TradeService {
    
    private final UserService userService;
    private final StockService stockService;
    private final TransactionRepository transactionRepository;
    
    public TradeService(UserService userService, 
                       StockService stockService,
                       TransactionRepository transactionRepository) {
        this.userService = userService;
        this.stockService = stockService;
        this.transactionRepository = transactionRepository;
    }
    
    @Transactional
    public User executeTrade(String username, String symbol, String type, Integer quantity) {
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Stock stock = stockService.getStockBySymbol(symbol)
            .orElseThrow(() -> new RuntimeException("Stock not found"));
        
        double totalCost = stock.getPrice() * quantity;
        
        if ("buy".equalsIgnoreCase(type)) {
            return executeBuy(user, stock, quantity, totalCost);
        } else if ("sell".equalsIgnoreCase(type)) {
            return executeSell(user, stock, quantity, totalCost);
        } else {
            throw new RuntimeException("Invalid trade type");
        }
    }
    
    private User executeBuy(User user, Stock stock, Integer quantity, double totalCost) {
        if (user.getBalance() < totalCost) {
            throw new RuntimeException("Insufficient balance");
        }
        
        user.setBalance(user.getBalance() - totalCost);
        
        User.PortfolioItem item = user.getPortfolio().get(stock.getSymbol());
        if (item != null) {
            // Update average price
            double newAvgPrice = ((item.getAvgPrice() * item.getQuantity()) + (stock.getPrice() * quantity)) 
                               / (item.getQuantity() + quantity);
            item.setQuantity(item.getQuantity() + quantity);
            item.setAvgPrice(Math.round(newAvgPrice * 100.0) / 100.0);
        } else {
            item = new User.PortfolioItem(quantity, stock.getPrice());
            user.getPortfolio().put(stock.getSymbol(), item);
        }
        
        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setUserId(user.getId());
        transaction.setUsername(user.getUsername());
        transaction.setSymbol(stock.getSymbol());
        transaction.setType("BUY");
        transaction.setQuantity(quantity);
        transaction.setPrice(stock.getPrice());
        transaction.setTotalAmount(totalCost);
        transactionRepository.save(transaction);
        
        return userService.updateUser(user);
    }
    
    private User executeSell(User user, Stock stock, Integer quantity, double totalCost) {
        User.PortfolioItem item = user.getPortfolio().get(stock.getSymbol());
        
        if (item == null || item.getQuantity() < quantity) {
            throw new RuntimeException("Not enough shares to sell");
        }
        
        user.setBalance(user.getBalance() + totalCost);
        
        item.setQuantity(item.getQuantity() - quantity);
        if (item.getQuantity() == 0) {
            user.getPortfolio().remove(stock.getSymbol());
        }
        
        // Record transaction
        Transaction transaction = new Transaction();
        transaction.setUserId(user.getId());
        transaction.setUsername(user.getUsername());
        transaction.setSymbol(stock.getSymbol());
        transaction.setType("SELL");
        transaction.setQuantity(quantity);
        transaction.setPrice(stock.getPrice());
        transaction.setTotalAmount(totalCost);
        transactionRepository.save(transaction);
        
        return userService.updateUser(user);
    }
    
    public List<Transaction> getUserTransactions(String username) {
        return transactionRepository.findByUsernameOrderByTimestampDesc(username);
    }
}