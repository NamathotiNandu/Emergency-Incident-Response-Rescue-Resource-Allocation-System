package com.aegis.response.service;

import com.aegis.response.entity.Response;
import com.aegis.response.repository.ResponseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResponseServiceTest {

    @Mock
    private ResponseRepository responseRepository;

    @Mock
    private IncidentClient incidentClient;

    @Mock
    private ResourceClient resourceClient;

    @InjectMocks
    private ResponseService responseService;

    @Test
    void shouldGetResponseById() {

        Response response = new Response();
        response.setId(1L);
        response.setIncidentId(1L);
        response.setResourceId(1L);
        response.setResponderName("aegisofficial");
        response.setResponseStatus("DISPATCHED");

        when(responseRepository.findById(1L))
                .thenReturn(Optional.of(response));

        Response result = responseService.getResponseById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("DISPATCHED", result.getResponseStatus());

        verify(responseRepository).findById(1L);
    }

    @Test
    void shouldDispatchIncidentAndResourceAndPersistResponse() {
        when(incidentClient.getIncident(1L, "Bearer token"))
                .thenReturn("{\"id\":1}");
        when(resourceClient.getResource(2L, "Bearer token"))
                .thenReturn("{\"id\":2}");
        when(responseRepository.save(any(Response.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Response result = responseService.createResponse(
                1L,
                2L,
                "responder",
                "Unit dispatched",
                "Bearer token"
        );

        assertEquals(1L, result.getIncidentId());
        assertEquals(2L, result.getResourceId());
        assertEquals("responder", result.getResponderName());
        assertEquals("DISPATCHED", result.getResponseStatus());
        assertNotNull(result.getCreatedAt());
        verify(incidentClient).updateIncidentStatus(
                1L,
                "IN_PROGRESS",
                "Bearer token"
        );
        verify(resourceClient).updateResourceAvailability(
                2L,
                "DEPLOYED",
                "Bearer token"
        );
        verify(responseRepository).save(any(Response.class));
    }

    @Test
    void shouldNotDispatchWhenIncidentDoesNotExist() {
        when(incidentClient.getIncident(99L, "Bearer token"))
                .thenThrow(new RuntimeException("Incident not found"));

        assertThrows(
                RuntimeException.class,
                () -> responseService.createResponse(
                        99L,
                        2L,
                        "responder",
                        null,
                        "Bearer token"
                )
        );

        verifyNoInteractions(resourceClient);
        verify(responseRepository, never()).save(any(Response.class));
    }

    @Test
    void shouldReturnNotFoundForUnknownResponse() {
        when(responseRepository.findById(404L))
                .thenReturn(Optional.empty());

        org.springframework.web.server.ResponseStatusException exception =
                assertThrows(
                        org.springframework.web.server.ResponseStatusException.class,
                        () -> responseService.getResponseById(404L)
                );

        assertEquals(
                org.springframework.http.HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }
}