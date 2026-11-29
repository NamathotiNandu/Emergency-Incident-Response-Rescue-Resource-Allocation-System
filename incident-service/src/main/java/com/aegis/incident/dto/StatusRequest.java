package com.aegis.incident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class StatusRequest {

    @NotBlank(message = "Status is required")
    @Pattern(
            regexp = "(?i)REPORTED|IN_PROGRESS|RESOLVED|CANCELLED",
            message = "Status must be REPORTED, IN_PROGRESS, RESOLVED, or CANCELLED"
    )
    private String status;

    public StatusRequest() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}