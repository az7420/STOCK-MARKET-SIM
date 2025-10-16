package com.stockmarket.service;

import com.stockmarket.model.Stock;
import com.stockmarket.repository.StockRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class StockService {
    
    private final StockRepository stockRepository;
    private static final Logger logger = LoggerFactory.getLogger(StockService.class);
    
    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }
    
    @PostConstruct
    public void initializeStocks() {
        try {
            if (stockRepository.count() == 0) {
            List<Stock> stocks = Arrays.asList(
                new Stock("RELIANCE", "Reliance Industries", 2500.00),
                new Stock("TCS", "Tata Consultancy Services", 3300.00),
                new Stock("INFY", "Infosys", 1400.00),
                new Stock("HDFCBANK", "HDFC Bank", 1600.00),
                new Stock("ICICIBANK", "ICICI Bank", 950.00),
                new Stock("LT", "Larsen & Toubro", 2600.00),
                new Stock("HINDUNILVR", "Hindustan Unilever", 2400.00),
                new Stock("BHARTIARTL", "Bharti Airtel", 800.00),
                new Stock("MARUTI", "Maruti Suzuki", 11000.00),
                new Stock("AXISBANK", "Axis Bank", 1100.00),
                new Stock("SBIN", "State Bank of India", 620.00),
                new Stock("KOTAKBANK", "Kotak Mahindra Bank", 1800.00),
                new Stock("BAJAJ-AUTO", "Bajaj Auto", 4800.00),
                new Stock("ULTRACEMCO", "UltraTech Cement", 8800.00),
                new Stock("ITC", "ITC", 420.00),
                new Stock("ONGC", "Oil and Natural Gas", 140.00),
                new Stock("POWERGRID", "Power Grid Corporation", 230.00),
                new Stock("TITAN", "Titan Company", 3100.00),
                new Stock("ASIANPAINT", "Asian Paints", 3200.00),
                new Stock("HCLTECH", "HCL Technologies", 1200.00),
                new Stock("WIPRO", "Wipro", 400.00),
                new Stock("BHARATFORG", "Bharat Forge", 900.00),
                new Stock("NTPC", "NTPC", 230.00),
                new Stock("BPCL", "Bharat Petroleum", 370.00),
                new Stock("SUNPHARMA", "Sun Pharmaceutical", 1000.00),
                new Stock("ADANIENT", "Adani Enterprises", 1700.00),
                new Stock("ADANIPORTS", "Adani Ports", 800.00),
                new Stock("EICHERMOT", "Eicher Motors", 3200.00),
                new Stock("TATASTEEL", "Tata Steel", 120.00),
                new Stock("COALINDIA", "Coal India", 220.00),
                new Stock("JSWSTEEL", "JSW Steel", 680.00),
                new Stock("BRITANNIA", "Britannia Industries", 4500.00),
                new Stock("HAVELLS", "Havells India", 1200.00),
                new Stock("GODREJPROP", "Godrej Properties", 1600.00),
                new Stock("DIVISLAB", "Divi's Laboratories", 4200.00),
                new Stock("M&M", "Mahindra & Mahindra", 1700.00)
            );
            
            // Initialize price history for each stock
            stocks.forEach(stock -> {
                stock.setPriceHistory(generatePriceHistory(stock.getPrice(), 168)); // 7 days * 24 hours
            });
            
            stockRepository.saveAll(stocks);
            }
        } catch (Exception ex) {
            // Likely MongoDB unreachable — skip initialization so app can still start for dev
            logger.warn("Skipping stock initialization because the database is unavailable: {}", ex.getMessage());
        }
    }
    
    private List<Double> generatePriceHistory(Double basePrice, int hours) {
        List<Double> history = new ArrayList<>();
        double price = basePrice;
        Random random = new Random();
        
        for (int i = 0; i < hours; i++) {
            double change = (random.nextDouble() - 0.5) * 0.04; // -2% to +2%
            price = Math.max(10.0, price * (1 + change));
            history.add(Math.round(price * 100.0) / 100.0);
        }
        
        return history;
    }
    
    @Scheduled(fixedRateString = "${stock.update.interval}")
    public void updateStockPrices() {
        try {
            List<Stock> stocks = stockRepository.findAll();
            Random random = new Random();

            stocks.forEach(stock -> {
                double changePercent = (random.nextDouble() - 0.5) * 4; // -2% to +2%
                double newPrice = Math.max(5.0, stock.getPrice() * (1 + changePercent / 100));
                newPrice = Math.round(newPrice * 100.0) / 100.0;

                stock.setChange(Math.round(changePercent * 100.0) / 100.0);
                stock.setPrice(newPrice);

                // Update history
                List<Double> history = stock.getPriceHistory();
                history.add(newPrice);
                if (history.size() > 168) { // Keep only last 7 days
                    history.remove(0);
                }
                stock.setPriceHistory(history);
            });

            stockRepository.saveAll(stocks);
        } catch (Exception ex) {
            // DB might be down; log and continue — scheduled task will try again later
            logger.debug("Skipping scheduled stock price update because DB is unavailable: {}", ex.getMessage());
        }
    }
    
    public List<Stock> getAllStocks() {
        return stockRepository.findAll();
    }
    
    public Optional<Stock> getStockBySymbol(String symbol) {
        return stockRepository.findBySymbol(symbol);
    }
}