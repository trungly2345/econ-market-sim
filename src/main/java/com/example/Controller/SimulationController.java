package com.example.Controller;


import com.example.Enums.ModelType;
import com.example.domain.*;
import org.springframework.web.bind.annotation.*;
import org.yaml.snakeyaml.error.Mark;
import com.example.solver.BisectionSolver;

import java.util.Optional;

@RestController
@RequestMapping("api/simulation")
public class SimulationController {
    BisectionSolver solver = new BisectionSolver();

    @CrossOrigin(origins = "http://localhost:63342")
    @GetMapping("/equilibrium")
    public EquilibriumResult getEquilibriumPrices(@RequestParam("demandIntercept") double demandIntercept,
                                                  @RequestParam("supplyIntercept") double supplyIntercept,
                                                  @RequestParam("good") String good,
                                                  @RequestParam("price") double price
                                               ) throws Exception{

        SupplyModel linear_supply = new LinearSupply(supplyIntercept, 1);
        DemandModel linear_demand = new LinearDemand(demandIntercept, 2);


        Market m = new Market(good, price, linear_demand, linear_supply);


        Optional<EquilibriumResult> result = solver.findEquilibrium(m,m.getPrice());

        return result.orElseThrow();



    }


    
}
