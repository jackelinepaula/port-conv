package com.jackeline.testcase.client;

import com.jackeline.testcase.dto.request.AuthorizationRequest;
import com.jackeline.testcase.dto.request.PortabilityRequest;
import com.jackeline.testcase.dto.response.AgendaResponse;
import com.jackeline.testcase.dto.response.AuthorizationResponse;
import com.jackeline.testcase.dto.response.PortabilityResponse;
import com.jackeline.testcase.dto.response.PortabilityStatusResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Component
public class CentralClient {

    private final RestClient restClient;

    public CentralClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<AgendaResponse> findAgenda(String beneficiarioId) {
        return restClient.get()
                .uri("/beneficiarios/{beneficiarioId}/agenda", beneficiarioId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    public AuthorizationResponse createAuthorization(AuthorizationRequest request) {
        return restClient.post()
                .uri("/autorizacoes")
                .body(request)
                .retrieve()
                .body(AuthorizationResponse.class);
    }

    public PortabilityResponse requestPortability(PortabilityRequest request) {
        return restClient.post()
                .uri("/operacoes-portabilidade")
                .body(request)
                .retrieve()
                .body(PortabilityResponse.class);
    }
    public Optional<PortabilityStatusResponse> findPortabilityStatus(String protocolo) {
        return Optional.ofNullable(
                restClient.get()
                        .uri("/operacoes-portabilidade/{protocolo}", protocolo)
                        .retrieve()
                        .body(PortabilityStatusResponse.class)
        );
    }

}
