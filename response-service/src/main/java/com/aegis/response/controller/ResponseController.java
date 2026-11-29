package com.aegis.response.controller;

import com.aegis.response.dto.ResponseRequest;
import com.aegis.response.dto.StatusRequest;
import com.aegis.response.entity.Response;
import com.aegis.response.service.ResponseService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/responses")
public class ResponseController {

    private final ResponseService responseService;

    public ResponseController(ResponseService responseService) {
        this.responseService = responseService;
    }

    @PostMapping
    public ResponseEntity<Response> createResponse(
            @Valid @RequestBody ResponseRequest request,
            Authentication authentication,
            @RequestHeader("Authorization") String authorizationHeader) {

        Response response = responseService.createResponse(
                request.getIncidentId(),
                request.getResourceId(),
                authentication.getName(),
                request.getNotes(),
                authorizationHeader
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<Response>> getAllResponses() {

        return ResponseEntity.ok(
                responseService.getAllResponses()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<Response> getResponseById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                responseService.getResponseById(id)
        );
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Response> updateResponseStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusRequest request) {

        return ResponseEntity.ok(
                responseService.updateResponseStatus(
                        id,
                        request.getStatus().toUpperCase(Locale.ROOT)
                )
        );
    }
}