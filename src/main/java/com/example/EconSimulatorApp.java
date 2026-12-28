package com.example;


import com.example.service.MarketDataService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class EconSimulatorApp {

    public static void main(String[] args) {
        SpringApplication.run(EconSimulatorApp.class, args);
    }

    @Bean
    public CommandLineRunner initializeMarketData(
            MarketDataService marketDataService) {

        return args -> {
            System.out.println("Importing EIA market data...");

            var prices = marketDataService.savePriceObservations();
            var quantities = marketDataService.saveQuantityObservations();

            System.out.println("Prices processed: " + prices.size());
            System.out.println("Quantities processed: " + quantities.size());

            System.out.println("Market data import completed.");
        };
    }
}