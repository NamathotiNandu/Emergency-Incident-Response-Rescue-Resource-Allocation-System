package com.aegis.auth.controller;

import com.aegis.auth.dto.LoginRequest;
import com.aegis.auth.dto.RegisterRequest;
import com.aegis.auth.entity.User;
import com.aegis.auth.service.AuthService;
import com.aegis.auth.service.LoginService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final LoginService loginService;

    public AuthController(
            AuthService authService,
            LoginService loginService) {

        this.authService = authService;
        this.loginService = loginService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @Valid @RequestBody RegisterRequest request) {

        if (!"RESPONDER".equalsIgnoreCase(request.getRole())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Public registration is limited to responders"
            );
        }

        User user = authService.register(request, "RESPONDER");

        return registeredUser(user);
    }

    @PostMapping("/register/official")
    public ResponseEntity<Map<String, Object>> registerOfficial(
            @Valid @RequestBody RegisterRequest request,
            Authentication authentication) {

        boolean isOfficial = authentication.getAuthorities().contains(
                new SimpleGrantedAuthority("ROLE_OFFICIAL")
        );
        if (!isOfficial) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only officials can register official accounts"
            );
        }
        if (!"OFFICIAL".equalsIgnoreCase(request.getRole())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Role must be OFFICIAL for this endpoint"
            );
        }

        return registeredUser(authService.register(request, "OFFICIAL"));
    }

    private ResponseEntity<Map<String, Object>> registeredUser(User user) {
        Map<String, Object> response = Map.of(
                "message", "User registered successfully",
                "userId", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "role", user.getRole()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody LoginRequest request) {

        Map<String, Object> response = loginService.login(
                request.getUsername(),
                request.getPassword()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> profile(
            Authentication authentication) {

        return ResponseEntity.ok(
                Map.of(
                        "message", "JWT authentication successful",
                        "username", authentication.getName(),
                        "authorities", authentication.getAuthorities()
                )
        );
    }
}