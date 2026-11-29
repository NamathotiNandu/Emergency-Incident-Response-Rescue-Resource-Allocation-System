package com.aegis.incident.controller;

import com.aegis.incident.dto.IncidentRequest;
import com.aegis.incident.dto.StatusRequest;
import com.aegis.incident.entity.Incident;
import com.aegis.incident.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) {
        this.incidentService = incidentService;
    }

    @PostMapping
    public ResponseEntity<Incident> createIncident(
            @Valid @RequestBody IncidentRequest request,
            Authentication authentication) {

        Incident incident = incidentService.createIncident(
                request.getIncidentType(),
                request.getLocation(),
                request.getSeverity(),
                request.getDescription(),
                authentication.getName()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(incident);
    }

    @GetMapping
    public ResponseEntity<List<Incident>> getAllIncidents() {

        return ResponseEntity.ok(
                incidentService.getAllIncidents()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Incident> getIncidentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                incidentService.getIncidentById(id)
        );
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Incident> updateIncidentStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {

        return ResponseEntity.ok(
                incidentService.updateIncidentStatus(
                        id,
                        request.getStatus().toUpperCase(Locale.ROOT)
                )
        );
    }
}