package com.example;

import com.example.Controller.MarketDataController;
import com.example.Enums.DataSource;
import com.example.Enums.PriceUnit;
import com.example.persistence.MarketPriceObservationEntity;
import com.example.persistence.MarketQuantityObservationEntity;
import com.example.service.MarketDataService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MarketDataController.class)

public class MarketDataControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MarketDataService dataService;

    @Test
    void shouldReturnEmptyPrices() throws Exception{
        when(dataService.getPriceObservations()).thenReturn(List.of());
        mockMvc.perform(get("/api/market/prices")).andExpect(status().isOk()).
                andExpect(jsonPath("$").isArray()).
                andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldReturnEmptyQuantities() throws Exception{
        when(dataService.getQuantityObservations()).thenReturn(List.of());
        mockMvc.perform(get("/api/market/quantities")).andExpect(status().isOk()).
                andExpect(jsonPath("$").isArray()).
                andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void shouldReturnPrices() throws Exception{
        var priceObservation = new MarketPriceObservationEntity(YearMonth.parse("2026-09"),new BigDecimal("26.05"), PriceUnit.USD_PER_MCF, DataSource.EIA);
        when(dataService.getPriceObservations()).thenReturn(List.of(priceObservation));
        mockMvc.perform(get("/api/market/prices")).andExpect(status().isOk()).
                andExpect(jsonPath("$").isArray()).
                andExpect(jsonPath("$",hasSize(1))).
                andExpect(jsonPath("$[0].period").value(("2026-09"))).
                andExpect(jsonPath("$[0].observedPrice").value((26.05))).
                andExpect(jsonPath("$[0].priceUnit").value("USD_PER_MCF")).
                andExpect(jsonPath("$[0].source").value("EIA"));
    }

    @Test
    void shouldReturnQuantities() throws Exception{
        var quantityObservation = new MarketQuantityObservationEntity(YearMonth.parse("2026-09"),new BigDecimal(110073), DataSource.EIA);
        when(dataService.getQuantityObservations()).thenReturn(List.of(quantityObservation));
        mockMvc.perform(get("/api/market/quantities")).andExpect(status().isOk()).
                andExpect(jsonPath("$").isArray()).
                andExpect(jsonPath("$",hasSize(1))).
                andExpect(jsonPath("$[0].period").value(("2026-09"))).
                andExpect(jsonPath("$[0].observedQuantity").value((110073))).
                andExpect(jsonPath("$[0].source").value("EIA"));
    }
}






