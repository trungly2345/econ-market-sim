package com.example.Controller;


import com.example.persistence.MarketPriceObservationEntity;
import com.example.persistence.MarketQuantityObservationEntity;
import com.example.service.MarketDataService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/market")
public class MarketDataController {

    private final MarketDataService marketDataService;

    public MarketDataController(MarketDataService marketDataService){
        this.marketDataService = marketDataService;
    }



    @GetMapping("/prices")
    public List<MarketPriceObservationEntity> getPrices(){
        return marketDataService.getPriceObservations();
    }

    @GetMapping("/quantities")
    public List<MarketQuantityObservationEntity> getQuantity(){
        return marketDataService.getQuantityObservations();
    }





    
}
