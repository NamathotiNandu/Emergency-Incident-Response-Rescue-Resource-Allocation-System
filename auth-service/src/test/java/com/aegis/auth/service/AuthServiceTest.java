package com.aegis.auth.service;

import com.aegis.auth.dto.RegisterRequest;
import com.aegis.auth.entity.User;
import com.aegis.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldHashPasswordAndAssignServerSelectedRole() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("field-responder");
        request.setEmail("responder@example.test");
        request.setPassword("strong-password");
        request.setRole("OFFICIAL");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User user = authService.register(request, "RESPONDER");

        assertEquals("RESPONDER", user.getRole());
        assertNotEquals("strong-password", user.getPassword());
        assertTrue(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder()
                .matches("strong-password", user.getPassword()));
    }

    @Test
    void shouldRejectDuplicateUsername() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("taken");
        when(userRepository.existsByUsername("taken")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> authService.register(request, "RESPONDER")
        );

        assertEquals(
                org.springframework.http.HttpStatus.CONFLICT,
                exception.getStatusCode()
        );
        verify(userRepository, never()).save(any());
    }
}
