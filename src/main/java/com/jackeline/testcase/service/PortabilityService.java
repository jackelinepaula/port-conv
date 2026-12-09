package com.jackeline.testcase.service;

import com.jackeline.testcase.client.CentralClient;
import com.jackeline.testcase.dto.request.AuthorizationRequest;
import com.jackeline.testcase.dto.request.PortabilityRequest;
import com.jackeline.testcase.dto.response.AgendaResponse;
import com.jackeline.testcase.dto.response.AuthorizationResponse;
import com.jackeline.testcase.dto.response.PortabilityResponse;
import com.jackeline.testcase.dto.response.PortabilityStatusResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PortabilityService {

    private final CentralClient centralClient;

    public PortabilityService(CentralClient centralClient) {
        this.centralClient = centralClient;
    }

    public List<AgendaResponse> findAgenda(String beneficiarioId) {
        return centralClient.findAgenda(beneficiarioId);
    }

    public AuthorizationResponse createAuthorization(AuthorizationRequest request) {
        return centralClient.createAuthorization(request);
    }

    public PortabilityResponse requestPortability(PortabilityRequest request) {
        return centralClient.requestPortability(request);
    }

    public Optional<PortabilityStatusResponse> findPortabilityStatus(String protocolo) {
        return centralClient.findPortabilityStatus(protocolo);
    }
}
