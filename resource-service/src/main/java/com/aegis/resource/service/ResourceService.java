package com.aegis.resource.service;

import com.aegis.resource.entity.Resource;
import com.aegis.resource.repository.ResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class ResourceService {

    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    public Resource createResource(
            String resourceType,
            String resourceName,
            String location,
            Integer quantity) {

        Resource resource = new Resource();

        resource.setResourceType(resourceType);
        resource.setResourceName(resourceName);
        resource.setLocation(location);
        resource.setQuantity(quantity);
        resource.setAvailability("AVAILABLE");
        resource.setUpdatedAt(LocalDateTime.now());

        return resourceRepository.save(resource);
    }

    public List<Resource> getAllResources() {
        return resourceRepository.findAll();
    }

    public Resource getResourceById(Long id) {

        return resourceRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Resource not found with id: " + id));
    }

    public Resource updateAvailability(
            Long id,
            String availability) {

        Resource resource = getResourceById(id);

        resource.setAvailability(availability.toUpperCase(Locale.ROOT));
        resource.setUpdatedAt(LocalDateTime.now());

        return resourceRepository.save(resource);
    }
}