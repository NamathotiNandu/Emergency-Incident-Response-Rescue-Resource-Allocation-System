package com.aegis.response.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class StatusRequest {

    @NotBlank(message = "Response status is required")
    @Pattern(
            regexp = "(?i)DISPATCHED|EN_ROUTE|ON_SCENE|COMPLETED|CANCELLED",
            message = "Status must be DISPATCHED, EN_ROUTE, ON_SCENE, COMPLETED, or CANCELLED"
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