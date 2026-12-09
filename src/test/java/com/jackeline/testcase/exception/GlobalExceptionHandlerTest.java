package com.jackeline.testcase.exception;

import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.mockito.Mockito.verifyNoInteractions;

import com.jackeline.testcase.controller.PortabilityController;
import com.jackeline.testcase.service.PortabilityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private MockMvc mockMvc;
    private PortabilityService portabilityService;

    @BeforeEach
    void setUp() {
        portabilityService = mock(PortabilityService.class);

        PortabilityController controller =
                new PortabilityController(portabilityService);

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldPreserveClientErrorStatus() throws Exception {

        when(portabilityService.findPortabilityStatus("PROTO123"))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        mockMvc.perform(get(
                        "/api/beneficiarios/operacoes-portabilidade/PROTO123"
                ))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn502WhenCentralReturnsServerError() throws Exception {

        when(portabilityService.findPortabilityStatus("PROTO123"))
                .thenThrow(new HttpServerErrorException(
                        HttpStatus.INTERNAL_SERVER_ERROR
                ));

        mockMvc.perform(get(
                        "/api/beneficiarios/operacoes-portabilidade/PROTO123"
                ))
                .andExpect(status().isBadGateway());
    }

    @Test
    void shouldReturn503WhenCentralIsUnavailable() throws Exception {

        when(portabilityService.findPortabilityStatus("PROTO123"))
                .thenThrow(new ResourceAccessException("Connection refused"));

        mockMvc.perform(get(
                        "/api/beneficiarios/operacoes-portabilidade/PROTO123"
                ))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void shouldReturn400WhenAuthorizationRequestIsInvalid() throws Exception {

        mockMvc.perform(post("/api/beneficiarios/autorizacoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "beneficiarioId": ""
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos."))
                .andExpect(jsonPath("$.erros[0]")
                        .value("O identificador do beneficiário é obrigatório"));

        verifyNoInteractions(portabilityService);
    }
}