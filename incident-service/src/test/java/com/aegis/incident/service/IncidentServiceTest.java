package com.aegis.incident.service;

import com.aegis.incident.entity.Incident;
import com.aegis.incident.repository.IncidentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @InjectMocks
    private IncidentService incidentService;

    @Test
    void shouldCreateIncidentWithReportedStatusAndReporter() {
        when(incidentRepository.save(any(Incident.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Incident incident = incidentService.createIncident(
                "Flood",
                "Zone 4",
                "critical",
                "Water rising",
                "official"
        );

        assertEquals("REPORTED", incident.getStatus());
        assertEquals("CRITICAL", incident.getSeverity());
        assertEquals("official", incident.getReportedBy());
        assertNotNull(incident.getCreatedAt());
    }

    @Test
    void shouldReturnNotFoundForUnknownIncident() {
        when(incidentRepository.findById(404L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> incidentService.getIncidentById(404L)
        );

        assertEquals(
                org.springframework.http.HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }
}
