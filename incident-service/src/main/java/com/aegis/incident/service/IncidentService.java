package com.aegis.incident.service;

import com.aegis.incident.entity.Incident;
import com.aegis.incident.repository.IncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public IncidentService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    public Incident createIncident(
            String incidentType,
            String location,
            String severity,
            String description,
            String reportedBy) {

        Incident incident = new Incident();

        incident.setIncidentType(incidentType);
        incident.setLocation(location);
        incident.setSeverity(severity.toUpperCase(Locale.ROOT));
        incident.setDescription(description);
        incident.setStatus("REPORTED");
        incident.setReportedBy(reportedBy);
        incident.setCreatedAt(LocalDateTime.now());

        return incidentRepository.save(incident);
    }

    public List<Incident> getAllIncidents() {
        return incidentRepository.findAll();
    }

    public Incident getIncidentById(Long id) {

        return incidentRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Incident not found with id: " + id
                        ));
    }

    public Incident updateIncidentStatus(Long id, String status) {

        Incident incident = getIncidentById(id);

        incident.setStatus(status);

        return incidentRepository.save(incident);
    }
}