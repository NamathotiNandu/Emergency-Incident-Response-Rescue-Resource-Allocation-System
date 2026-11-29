package com.aegis.response.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class IncidentClient {

    private final RestClient restClient;

    public IncidentClient(
            @Qualifier("loadBalancedRestClientBuilder")
            RestClient.Builder restClientBuilder) {

        this.restClient = restClientBuilder.build();
    }

    public String getIncident(Long incidentId, String authorizationHeader) {

        return restClient.get()
                .uri("http://INCIDENT-SERVICE/incidents/{id}", incidentId)
                .header("Authorization", authorizationHeader)
                .retrieve()
                .body(String.class);
    }

    public void updateIncidentStatus(
            Long incidentId,
            String status,
            String authorizationHeader) {

        restClient.put()
                .uri("http://INCIDENT-SERVICE/incidents/{id}/status", incidentId)
                .header("Authorization", authorizationHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("status", status))
                .retrieve()
                .toBodilessEntity();
    }
}