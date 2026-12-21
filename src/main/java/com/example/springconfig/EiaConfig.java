package com.example.springconfig;

import java.net.http.HttpClient;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.client.EiaClient;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * Manages the dependecy of the EIA class
 * 
 * 
 */
@Configuration
public class EiaConfig {

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        return builder
                .baseUrl(baseUrl)
                .defaultHeader("Accept", "application/json")
                .requestFactory(new SimpleClientHttpRequestFactory())
                .build();
    }

    @Bean
    public HttpClient httpClient() {
        return HttpClient.newHttpClient();
    }

    @Value("${eia.base-url}")
    private String baseUrl;

    @Value("${eia.api-key}")
    private String apiKey;
  

    @Bean
    public EiaClient eiaClient(RestClient restClient) { return new EiaClient(restClient, apiKey); }

}
