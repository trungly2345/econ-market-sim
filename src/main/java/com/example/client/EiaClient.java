package com.example.client;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;

import java.util.ArrayList;
import java.util.List;

import com.example.dto.EiaObservationDTO;
import com.fasterxml.jackson.databind.ObjectMapper;

import tools.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;



public class EiaClient {

  private final RestClient client;
  private final String apiKey;


  public EiaClient(RestClient client,  String apiKey) {
    this.client = client;
    this.apiKey = apiKey;

  }

  public List<EiaObservationDTO> fetchObservationData(String route) throws IOException {

    ResponseEntity<JsonNode> response = client.get().uri("/" +route + "&api_key="+apiKey).retrieve().toEntity(JsonNode.class);

    List<EiaObservationDTO> eiaData = new ArrayList<>();


    JsonNode root = response.getBody();

    if (root == null ){
      throw new IOException("Empty Response body");
    }
    JsonNode dataNode = root.path("response").path("data");

    if(!dataNode.isArray()){
      throw new IOException("Data node is not an array");
    }

      for (JsonNode observation: dataNode){
      String period = observation.path("period").asText();
      String duoarea = observation.path("duoarea").asText();
      String product_name = observation.path("product-name").asText();
      BigDecimal value = new BigDecimal(observation.path("value").asText());

      EiaObservationDTO dto = new EiaObservationDTO();
      dto.setPeriod(period);
      dto.setDuoarea(duoarea);
      dto.setProductName(product_name);
      dto.setValue(value);
      eiaData.add(dto);
      }

    return eiaData;
  
  }

  

}