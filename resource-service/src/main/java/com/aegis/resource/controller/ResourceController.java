package com.aegis.resource.controller;

import com.aegis.resource.dto.AvailabilityRequest;
import com.aegis.resource.dto.ResourceRequest;
import com.aegis.resource.entity.Resource;
import com.aegis.resource.service.ResourceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/resources")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @PostMapping
    public ResponseEntity<Resource> createResource(
            @Valid @RequestBody ResourceRequest request) {

        Resource resource = resourceService.createResource(
                request.getResourceType(),
                request.getResourceName(),
                request.getLocation(),
                request.getQuantity()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resource);
    }

    @GetMapping
    public ResponseEntity<List<Resource>> getAllResources() {

        return ResponseEntity.ok(
                resourceService.getAllResources()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Resource> getResourceById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                resourceService.getResourceById(id)
        );
    }

    @PutMapping("/{id}/availability")
    public ResponseEntity<Resource> updateAvailability(
            @PathVariable Long id,
            @Valid @RequestBody AvailabilityRequest request) {

        return ResponseEntity.ok(
                resourceService.updateAvailability(
                        id,
                        request.getAvailability().toUpperCase(Locale.ROOT)
                )
        );
    }
}