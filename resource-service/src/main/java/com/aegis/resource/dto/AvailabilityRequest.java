package com.aegis.resource.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class AvailabilityRequest {

    @NotBlank(message = "Availability is required")
    @Pattern(
            regexp = "(?i)AVAILABLE|DEPLOYED|UNAVAILABLE",
            message = "Availability must be AVAILABLE, DEPLOYED, or UNAVAILABLE"
    )
    private String availability;

    public AvailabilityRequest() {
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }
}