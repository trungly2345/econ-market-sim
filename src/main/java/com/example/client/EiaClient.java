package com.example.client;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import com.example.dto.EiaObservationDTO;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.web.client.RestClient;

import java.net.http.HttpRequest;


public class EiaClient {

  private final RestClient client;
  private final String apiKey;


  public EiaClient(RestClient client,  String apiKey) {
    this.client = client;
    this.apiKey = apiKey;

  }

  public List<EiaObservationDTO> fetchPriceData(String route) throws IOException, InterruptedException {

    System.out.println("Status Code " + response.statusCode());
    System.out.println(response.version());
    System.out.println(apiKey.equals(System.getenv("EIA_API_KEY")));

    List<EiaObservationDTO> eiaData = new ArrayList<>();

    if (response.statusCode() != 200) { throw new IOException("Status Code " + response.statusCode()); }
      String contentType = response.headers().firstValue("Content-Type").orElse("");

    String mediaType = contentType.split(";", 2)[0].trim();

    if (!mediaType.equalsIgnoreCase("application/json")) {
      throw new IOException(
              "Expected JSON but received: " +
                      (mediaType.isEmpty() ? "Missing Content-Type" : mediaType)
      );
    }

      JsonNode dataNode = root.path("response").path("data");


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

    // System.out.println(response.body());
    return eiaData;
  
  }

  public List<EiaObservationDTO> fetchQuantityData(String route) throws IOException, InterruptedException {

    String uri = baseUrl + "/" + route + "&api_key=" + apiKey;

    HttpRequest request = HttpRequest.newBuilder().header("Accept", "application/json").uri(URI.create(uri)).GET()

        .build();

    ObjectMapper mapper = new ObjectMapper();    

    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
    System.out.println("Status Code " + response.statusCode());
    System.out.println(response.version());
    System.out.println(apiKey.equals(System.getenv("EIA_API_KEY")));


    List<EiaObservationDTO> eiaData = new ArrayList<>();
    if (response.statusCode() != 200) { throw new IOException("Status Code " + response.statusCode()); }
    String contentType = response.headers().firstValue("Content-Type").orElse("");

    String mediaType = contentType.split(";", 2)[0].trim();

    if (!mediaType.equalsIgnoreCase("application/json")) {
      throw new IOException(
              "Expected JSON but received: " +
                      (mediaType.isEmpty() ? "Missing Content-Type" : mediaType)
      );
    }
      JsonNode root = mapper.readTree(response.body());
      JsonNode dataNode = root.path("response").path("data");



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




    // System.out.println(response.body());
    return eiaData;
  
  }


  

}