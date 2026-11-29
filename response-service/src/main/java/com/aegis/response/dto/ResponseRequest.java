package com.aegis.response.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public class ResponseRequest {

    @NotNull(message = "Incident ID is required")
    @Positive(message = "Incident ID must be positive")
    private Long incidentId;

    @NotNull(message = "Resource ID is required")
    @Positive(message = "Resource ID must be positive")
    private Long resourceId;

    @Size(max = 500, message = "Notes must not exceed 500 characters")
    private String notes;

    public ResponseRequest() {
    }

    public Long getIncidentId() {
        return incidentId;
    }

    public void setIncidentId(Long incidentId) {
        this.incidentId = incidentId;
    }

    public Long getResourceId() {
        return resourceId;
    }

    public void setResourceId(Long resourceId) {
        this.resourceId = resourceId;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}