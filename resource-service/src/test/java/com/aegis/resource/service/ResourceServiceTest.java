package com.aegis.resource.service;

import com.aegis.resource.entity.Resource;
import com.aegis.resource.repository.ResourceRepository;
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
class ResourceServiceTest {

    @Mock
    private ResourceRepository resourceRepository;

    @InjectMocks
    private ResourceService resourceService;

    @Test
    void shouldCreateAvailableResource() {
        when(resourceRepository.save(any(Resource.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Resource resource = resourceService.createResource(
                "Medical",
                "First aid kit",
                "Zone 2",
                12
        );

        assertEquals("AVAILABLE", resource.getAvailability());
        assertEquals(12, resource.getQuantity());
        assertNotNull(resource.getUpdatedAt());
    }

    @Test
    void shouldReturnNotFoundForUnknownResource() {
        when(resourceRepository.findById(404L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> resourceService.getResourceById(404L)
        );

        assertEquals(
                org.springframework.http.HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );
    }
}
