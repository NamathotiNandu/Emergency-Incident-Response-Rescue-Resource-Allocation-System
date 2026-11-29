package com.aegis.response.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class ResourceClient {

    private final RestClient restClient;

    public ResourceClient(
            @Qualifier("loadBalancedRestClientBuilder")
            RestClient.Builder restClientBuilder) {

        this.restClient = restClientBuilder.build();
    }

    public String getResource(Long resourceId, String authorizationHeader) {

        return restClient.get()
                .uri("http://RESOURCE-SERVICE/resources/{id}", resourceId)
                .header("Authorization", authorizationHeader)
                .retrieve()
                .body(String.class);
    }

    public void updateResourceAvailability(
            Long resourceId,
            String availability,
            String authorizationHeader) {

        restClient.put()
                .uri("http://RESOURCE-SERVICE/resources/{id}/availability", resourceId)
                .header("Authorization", authorizationHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("availability", availability))
                .retrieve()
                .toBodilessEntity();
    }
}