package com.jackeline.testcase.client;

import com.jackeline.testcase.dto.request.AuthorizationRequest;
import com.jackeline.testcase.dto.request.PortabilityRequest;
import com.jackeline.testcase.dto.response.AgendaResponse;
import com.jackeline.testcase.dto.response.AuthorizationResponse;
import com.jackeline.testcase.dto.response.PortabilityResponse;
import com.jackeline.testcase.dto.response.PortabilityStatusResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class CentralClientTest {

    private MockRestServiceServer server;
    private CentralClient centralClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("http://localhost:4000");

        server = MockRestServiceServer.bindTo(builder).build();

        centralClient = new CentralClient(builder.build());
    }

    @Test
    void shouldFindAgenda() {

        server.expect(requestTo("http://localhost:4000/beneficiarios/BEN001/agenda"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                    [
                        {
                            "parcelaId": "P001",
                            "convenioId": "C001",
                            "valor": 150.00,
                            "dataDesconto": "2027-01-10",
                            "status": "DISPONIVEL"
                        }
                    ]
                    """, MediaType.APPLICATION_JSON));

        List<AgendaResponse> result = centralClient.findAgenda("BEN001");

        assertEquals(1, result.size());
        assertEquals("P001", result.get(0).parcelaId());
        assertEquals(new BigDecimal("150.00"), result.get(0).valor());

        server.verify();
    }

    @Test
    void shouldReturnEmptyAgenda() {

        server.expect(requestTo("http://localhost:4000/beneficiarios/BEN999/agenda"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        List<AgendaResponse> result = centralClient.findAgenda("BEN999");

        assertNotNull(result);
        assertTrue(result.isEmpty());

        server.verify();
    }

    @Test
    void shouldCreateAuthorization() {

        server.expect(requestTo("http://localhost:4000/autorizacoes"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                    {
                        "beneficiarioId": "BEN001"
                    }
                    """))
                .andRespond(withStatus(org.springframework.http.HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                            {
                                "autorizacaoId": "AUTH123"
                            }
                            """));

        AuthorizationResponse result = centralClient.createAuthorization(
                new AuthorizationRequest("BEN001")
        );

        assertEquals("AUTH123", result.autorizacaoId());

        server.verify();
    }

    @Test
    void shouldRequestPortability() {

        PortabilityRequest request = new PortabilityRequest(
                "BEN001",
                List.of("P001", "P002"),
                new PortabilityRequest.DestinationAccount(
                        "001", "1234", "56789", "0"
                )
        );

        server.expect(requestTo("http://localhost:4000/operacoes-portabilidade"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                    {
                        "beneficiarioId": "BEN001",
                        "parcelasIds": ["P001", "P002"],
                        "destinationAccount": {
                            "banco": "001",
                            "agencia": "1234",
                            "conta": "56789",
                            "digito": "0"
                        }
                    }
                    """))
                .andRespond(withStatus(org.springframework.http.HttpStatus.ACCEPTED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                            {
                                "protocolo": "PROTO123"
                            }
                            """));

        PortabilityResponse result = centralClient.requestPortability(request);

        assertEquals("PROTO123", result.protocolo());

        server.verify();
    }

    @Test
    void shouldReturnPortabilityStatus() {

        server.expect(requestTo("http://localhost:4000/operacoes-portabilidade/PROTO123"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                    {
                        "status": "CONFIRMADA",
                        "motivoRejeicao": null
                    }
                    """, MediaType.APPLICATION_JSON));

        Optional<PortabilityStatusResponse> result =
                centralClient.findPortabilityStatus("PROTO123");

        assertTrue(result.isPresent());
        assertEquals("CONFIRMADA", result.get().status());

        server.verify();
    }

    @Test
    void shouldReturnEmptyWhenStatusIsNotAvailable() {

        server.expect(requestTo("http://localhost:4000/operacoes-portabilidade/PROTO123"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(org.springframework.http.HttpStatus.NO_CONTENT));

        Optional<PortabilityStatusResponse> result =
                centralClient.findPortabilityStatus("PROTO123");

        assertTrue(result.isEmpty());

        server.verify();
    }

    @Test
    void shouldThrowExceptionWhenProtocolDoesNotExist() {

        server.expect(requestTo("http://localhost:4000/operacoes-portabilidade/INVALIDO"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(org.springframework.http.HttpStatus.NOT_FOUND));

        assertThrows(
                RestClientResponseException.class,
                () -> centralClient.findPortabilityStatus("INVALIDO")
        );

        server.verify();
    }
}