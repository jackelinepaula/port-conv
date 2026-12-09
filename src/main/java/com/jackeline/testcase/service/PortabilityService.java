package com.jackeline.testcase.service;

import com.jackeline.testcase.client.CentralClient;
import com.jackeline.testcase.dto.request.AuthorizationRequest;
import com.jackeline.testcase.dto.request.PortabilityRequest;
import com.jackeline.testcase.dto.response.AgendaResponse;
import com.jackeline.testcase.dto.response.AuthorizationResponse;
import com.jackeline.testcase.dto.response.PortabilityResponse;
import com.jackeline.testcase.dto.response.PortabilityStatusResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class PortabilityService {

    private final CentralClient centralClient;

    private final ConcurrentMap<String, CachedRequest> portabilityRequests =
            new ConcurrentHashMap<>();

    public PortabilityService(CentralClient centralClient) {
        this.centralClient = centralClient;
    }

    public List<AgendaResponse> findAgenda(String beneficiarioId) {
        return centralClient.findAgenda(beneficiarioId);
    }

    public AuthorizationResponse createAuthorization(AuthorizationRequest request) {
        return centralClient.createAuthorization(request);
    }

    public PortabilityResponse requestPortability(
            String idempotencyKey,
            PortabilityRequest request
    ) {
        PortabilityRequest normalizedRequest = new PortabilityRequest(
                request.beneficiarioId(),
                request.parcelasIds().stream().sorted().toList(),
                request.destinationAccount()
        );

        CachedRequest cachedRequest = portabilityRequests.computeIfAbsent(
                idempotencyKey,
                key -> new CachedRequest(
                        normalizedRequest,
                        centralClient.requestPortability(normalizedRequest)
                )
        );

        if (!cachedRequest.request().equals(normalizedRequest)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A chave de idempotência já foi utilizada em outra solicitação."
            );
        }

        return cachedRequest.response();
    }

    public Optional<PortabilityStatusResponse> findPortabilityStatus(String protocolo) {
        return centralClient.findPortabilityStatus(protocolo);
    }

    private record CachedRequest(
            PortabilityRequest request,
            PortabilityResponse response
    ) {}
}