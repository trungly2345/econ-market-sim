package com.example.Controller;


import com.example.Enums.ModelType;
import com.example.domain.*;
import com.example.persistence.MarketPriceObservationEntity;
import com.example.persistence.MarketQuantityObservationEntity;
import com.example.service.MarketDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.yaml.snakeyaml.error.Mark;
import com.example.solver.BisectionSolver;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("api/simulation")
public class SimulationController {
    BisectionSolver solver = new BisectionSolver();

    private final MarketDataService service;

    public SimulationController(MarketDataService service){
        this.service = service;
    }

    @CrossOrigin(origins = "http://localhost:63342")
    @GetMapping("/equilibrium")
    public ResponseEntity<?> getEquilibriumPrices(@RequestParam("demandIntercept") double demandIntercept,
                                                  @RequestParam("supplyIntercept") double supplyIntercept,
                                                  @RequestParam("good") String good,
                                                  @RequestParam("price") double price
                                               ) throws Exception{

        SupplyModel linear_supply = new LinearSupply(supplyIntercept, 1);
        DemandModel linear_demand = new LinearDemand(demandIntercept, 2);


        Market m = new Market(good, price, linear_demand, linear_supply);


        Optional<EquilibriumResult> result = solver.findEquilibrium(m,m.getPrice());

        if (result.isEmpty()) {
            return ResponseEntity.status(422).body(
                    Map.of("message", "No equilibrium found for these inputs.")
            );
        }

        return ResponseEntity.ok(result.get());


    }



    @CrossOrigin(origins = "http://localhost:63342")
    @GetMapping("/historical/{good}")
    public ResponseEntity<?> getHistoricalMarket(@PathVariable("good") String good,
                                                 @RequestParam("period") YearMonth period
                                                 ) throws Exception{


        // Hard coded for now, will change later
        double demandSlope = 2;
        double supplySlope = 1;

        if (!good.equals("natural-gas")){
                return ResponseEntity.notFound().build();
        }



        var historicalQuantity = service.getQuantityByPeriod(period);

        var historicalPrice = service.getPriceByPeriod(period);


        if(historicalPrice.isEmpty() || historicalQuantity.isEmpty()){
            return ResponseEntity.notFound().build();
        }

        var price = historicalPrice.get().getObservedPrice().doubleValue();
        var quantity = historicalQuantity.get().getObservedQuantity().doubleValue();



        var demandIntercept = quantity + demandSlope*price;

        var supplyIntercept = quantity - supplySlope*price;

        return ResponseEntity.ok(Map.of(
                "good", good,
                "period", period.toString(),
                "historicalPrice", price,
                "historicalQuantity", quantity,
                "demandIntercept", demandIntercept,
                "supplyIntercept", supplyIntercept,
                "demandSlope", demandSlope,
                "supplySlope", supplySlope
        ));


    }


    
}
