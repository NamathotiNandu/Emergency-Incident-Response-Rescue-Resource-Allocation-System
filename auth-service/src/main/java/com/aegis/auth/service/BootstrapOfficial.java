package com.aegis.auth.service;

import com.aegis.auth.dto.RegisterRequest;
import com.aegis.auth.repository.UserRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class BootstrapOfficial implements ApplicationRunner {

    private final AuthService authService;
    private final UserRepository userRepository;
    private final Validator validator;

    @Value("${AEGIS_BOOTSTRAP_OFFICIAL_USERNAME:}")
    private String username;

    @Value("${AEGIS_BOOTSTRAP_OFFICIAL_EMAIL:}")
    private String email;

    @Value("${AEGIS_BOOTSTRAP_OFFICIAL_PASSWORD:}")
    private String password;

    public BootstrapOfficial(
            AuthService authService,
            UserRepository userRepository,
            Validator validator) {
        this.authService = authService;
        this.userRepository = userRepository;
        this.validator = validator;
    }

    @Override
    public void run(ApplicationArguments args) {
        boolean configured = !username.isBlank()
                || !email.isBlank()
                || !password.isBlank();
        if (!configured) {
            return;
        }

        if (username.isBlank() || email.isBlank() || password.length() < 8) {
            throw new IllegalStateException(
                    "Bootstrap official requires username, email, and a password of at least 8 characters"
            );
        }

        if (userRepository.existsByUsername(username)) {
            return;
        }

        RegisterRequest request = new RegisterRequest();
        request.setUsername(username);
        request.setEmail(email);
        request.setPassword(password);
        request.setRole("OFFICIAL");
        Set<ConstraintViolation<RegisterRequest>> violations =
                validator.validate(request);
        if (!violations.isEmpty()) {
            throw new IllegalStateException(
                    "Bootstrap official configuration is invalid: "
                            + violations.iterator().next().getMessage()
            );
        }
        authService.register(request, "OFFICIAL");
    }
}
