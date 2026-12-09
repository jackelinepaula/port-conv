package com.jackeline.testcase.controller;

import com.jackeline.testcase.dto.request.PortabilityRequest;
import com.jackeline.testcase.dto.response.PortabilityResponse;
import com.jackeline.testcase.dto.response.PortabilityStatusResponse;
import com.jackeline.testcase.service.PortabilityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import java.net.URI;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import static org.mockito.ArgumentMatchers.any;

@WebMvcTest(PortabilityController.class)
class PortabilityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PortabilityService portabilityService;

    @Test
    void shouldReturn200WhenPortabilityStatusExists() throws Exception {

        PortabilityStatusResponse response =
                new PortabilityStatusResponse("CONFIRMADA", null);

        when(portabilityService.findPortabilityStatus("123"))
                .thenReturn(Optional.of(response));

        mockMvc.perform(get("/api/beneficiarios/operacoes-portabilidade/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMADA"));
    }

    @Test
    void shouldReturn204WhenPortabilityStatusDoesNotExistYet() throws Exception {

        when(portabilityService.findPortabilityStatus("123"))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/beneficiarios/operacoes-portabilidade/123"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void shouldRejectBlankProtocol() throws Exception {
        mockMvc.perform(get(URI.create(
                        "/api/beneficiarios/operacoes-portabilidade/%20"
                )))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(portabilityService);
    }

    @Test
    void shouldReturnRejectionReasonWhenPortabilityIsRejected() throws Exception {

        PortabilityStatusResponse response =
                new PortabilityStatusResponse(
                        "REJEITADA",
                        "Dados bancários inválidos"
                );

        when(portabilityService.findPortabilityStatus("123"))
                .thenReturn(Optional.of(response));

        mockMvc.perform(get("/api/beneficiarios/operacoes-portabilidade/123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJEITADA"))
                .andExpect(jsonPath("$.motivoRejeicao")
                        .value("Dados bancários inválidos"));
    }

    @Test
    void shouldAcceptPortabilityRequestWithIdempotencyKey() throws Exception {

        when(portabilityService.requestPortability(
                eq("key-123"),
                any(PortabilityRequest.class)
        )).thenReturn(new PortabilityResponse("PROTOCOLO-123"));

        mockMvc.perform(post("/api/beneficiarios/operacoes-portabilidade")
                        .header("Idempotency-Key", "key-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "beneficiarioId": "BEN001",
                                "parcelasIds": ["PARC001", "PARC002"],
                                "destinationAccount": {
                                    "banco": "001",
                                    "agencia": "1234",
                                    "conta": "56789",
                                    "digito": "0"
                                }
                            }
                            """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.protocolo").value("PROTOCOLO-123"));

        verify(portabilityService).requestPortability(
                eq("key-123"),
                any(PortabilityRequest.class)
        );
    }

    @Test
    void shouldRejectBlankIdempotencyKey() throws Exception {

        mockMvc.perform(post("/api/beneficiarios/operacoes-portabilidade")
                        .header("Idempotency-Key", "")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "beneficiarioId": "BEN001",
                                "parcelasIds": ["PARC001"],
                                "destinationAccount": {
                                    "banco": "001",
                                    "agencia": "1234",
                                    "conta": "56789",
                                    "digito": "0"
                                }
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(portabilityService);
    }

    @Test
    void shouldRejectRequestWithoutIdempotencyKey() throws Exception {

        mockMvc.perform(post("/api/beneficiarios/operacoes-portabilidade")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "beneficiarioId": "BEN001",
                                "parcelasIds": ["PARC001"],
                                "destinationAccount": {
                                    "banco": "001",
                                    "agencia": "1234",
                                    "conta": "56789",
                                    "digito": "0"
                                }
                            }
                            """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(portabilityService);
    }
}
