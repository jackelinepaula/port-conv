package com.jackeline.testcase.controller;

import com.jackeline.testcase.dto.response.PortabilityStatusResponse;
import com.jackeline.testcase.service.PortabilityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.util.Optional;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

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
}
