package com.aegis.response.service;

import com.aegis.response.entity.Response;
import com.aegis.response.repository.ResponseRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class ResponseService {

    private final ResponseRepository responseRepository;
    private final IncidentClient incidentClient;
    private final ResourceClient resourceClient;

    public ResponseService(
            ResponseRepository responseRepository,
            IncidentClient incidentClient,
            ResourceClient resourceClient) {

        this.responseRepository = responseRepository;
        this.incidentClient = incidentClient;
        this.resourceClient = resourceClient;
    }

    public Response createResponse(
            Long incidentId,
            Long resourceId,
            String responderName,
            String notes,
            String authorizationHeader) {

        try {
            incidentClient.getIncident(
                    incidentId,
                    authorizationHeader
            );
            resourceClient.getResource(
                    resourceId,
                    authorizationHeader
            );
            resourceClient.updateResourceAvailability(
                    resourceId,
                    "DEPLOYED",
                    authorizationHeader
            );
            incidentClient.updateIncidentStatus(
                    incidentId,
                    "IN_PROGRESS",
                    authorizationHeader
            );
        } catch (RestClientResponseException exception) {
            HttpStatusCode status = exception.getStatusCode().is4xxClientError()
                    ? exception.getStatusCode()
                    : HttpStatus.BAD_GATEWAY;
            throw new ResponseStatusException(
                    status,
                    "Incident or resource service rejected the dispatch request",
                    exception
            );
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Incident or resource service is unavailable",
                    exception
            );
        } catch (RestClientException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "Incident or resource service request failed",
                    exception
            );
        }

        // Create response
        Response response = new Response();

        response.setIncidentId(incidentId);
        response.setResourceId(resourceId);
        response.setResponderName(responderName);
        response.setResponseStatus("DISPATCHED");
        response.setNotes(notes);
        response.setCreatedAt(LocalDateTime.now());

        return responseRepository.save(response);
    }

    public List<Response> getAllResponses() {

        return responseRepository.findAll();
    }

    public Response getResponseById(Long id) {

        return responseRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Response not found with id: " + id
                        )
                );
    }

    public Response updateResponseStatus(
            Long id,
            String status) {

        Response response = getResponseById(id);

        response.setResponseStatus(status.toUpperCase(Locale.ROOT));

        return responseRepository.save(response);
    }
}