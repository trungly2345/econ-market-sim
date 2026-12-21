package com.example;


/***
 * @TODO: WILL USE LATER, DON'T NEED FOR NOW
 *  MAKING A REPO FOR MARKET PRICE
 */

import java.io.IOException;
import java.time.YearMonth;

import com.example.persistence.MarketPriceObservationEntity;
import com.example.repository.MarketQuantityRepository;
import tools.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;

import com.example.client.EiaClient;
import com.example.persistence.MarketQuantityObservationEntity;
import com.example.service.MarketDataService;
import com.example.repository.MarketPriceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class FetchDataTest {
    @Autowired
    MarketPriceRepository priceRepository;

    @Autowired
    MarketQuantityRepository quantityRepository;

    @Autowired
    MarketDataService service;

    @Autowired
    private EiaClient client;

    @Autowired
    private RestClient restClient;

    @Value("${eia.api-key}")
    private String apiKey;


   @Test
  void testFetch() throws IOException, InterruptedException, Exception {

     String apiKey = System.getenv("EIA_API_KEY");
       System.out.println("API key length: " + apiKey.length());

       var priceData = service.getNaturalGasPrices();
       System.out.println("===========Market Price=============");

       for (MarketPriceObservationEntity observation : priceData) {
           System.out.println(observation.getPeriod() + " " + observation.getObservedPrice());
           System.out.println(observation.toString());
       }

       assertFalse(priceData.isEmpty());




       var quantityData = service.getNaturalGasConsumption();
       System.out.println("===========Market Quantity=============");

        for (MarketQuantityObservationEntity observation : quantityData) {
            System.out.println(observation.getPeriod() + " " + observation.getObservedQuantity());
            System.out.println(observation.toString());
        }
        assertFalse(quantityData.isEmpty());
    }


    @Test
    void savePriceObservations() throws Exception{
       var observations = service.savePriceObservations();

       assertFalse(observations.isEmpty());

    }

    @Test
    void saveQuantityObservations() throws Exception {
       var observations = service.saveQuantityObservations();
       assertFalse(observations.isEmpty());
    }

    @Test
    void shouldNotDuplicatePriceObservations() throws Exception{
       service.savePriceObservations();
       long countBefore = priceRepository.count();
       service.savePriceObservations();
       long countAfter = priceRepository.count();
       assertEquals(countBefore,countAfter);
    }


    @Test
    void shouldNotDuplicateQuantityObservations() throws Exception{
        service.saveQuantityObservations();
        long countBefore = quantityRepository.count();
        service.saveQuantityObservations();
        long countAfter = quantityRepository.count();
        assertEquals(countBefore,countAfter);
    }

    @Test
    void shouldFetchTestDataUsingRestClient(){

        var response = restClient.get().uri(uriBuilder -> uriBuilder.path("/natural-gas/pri/sum/data/").queryParam("length", 1).queryParam("api_key", apiKey).build()).retrieve().toEntity(JsonNode.class);
        assertEquals(200, response.getStatusCode().value());
        JsonNode root = response.getBody();
        assertNotNull(root);
        JsonNode dataNode = root.path("response").path("data");
        assertTrue(dataNode.isArray());
        assertEquals(1,dataNode.size());


    }

}