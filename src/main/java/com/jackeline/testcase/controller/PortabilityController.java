package com.jackeline.testcase.controller;

import com.jackeline.testcase.dto.response.AgendaResponse;
import com.jackeline.testcase.dto.request.AuthorizationRequest;
import com.jackeline.testcase.dto.response.AuthorizationResponse;
import com.jackeline.testcase.dto.request.PortabilityRequest;
import com.jackeline.testcase.dto.response.PortabilityResponse;
import com.jackeline.testcase.dto.response.PortabilityStatusResponse;
import com.jackeline.testcase.service.PortabilityService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/beneficiarios")
public class PortabilityController {

    private final PortabilityService portabilityService;

    public PortabilityController(PortabilityService portabilityService) {
        this.portabilityService = portabilityService;
    }

    @GetMapping("/{beneficiarioId}/agenda")
    public List<AgendaResponse> findAgenda(
            @PathVariable String beneficiarioId
    ) {
        return portabilityService.findAgenda(beneficiarioId);
    }

    @PostMapping("/autorizacoes")
    public ResponseEntity<AuthorizationResponse> authorize(
            @Valid @RequestBody AuthorizationRequest request
    ) {
        AuthorizationResponse response = portabilityService.createAuthorization(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/operacoes-portabilidade")
    public ResponseEntity<PortabilityResponse> requestPortability(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody PortabilityRequest request
    ) {
        if (idempotencyKey.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        PortabilityResponse response =
                portabilityService.requestPortability(idempotencyKey, request);

        return ResponseEntity.accepted().body(response);
    }

    @GetMapping("/operacoes-portabilidade/{protocolo}")
    public ResponseEntity<PortabilityStatusResponse> findPortabilityStatus(
            @PathVariable String protocolo
    ) {
        if (protocolo.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        return portabilityService.findPortabilityStatus(protocolo)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}