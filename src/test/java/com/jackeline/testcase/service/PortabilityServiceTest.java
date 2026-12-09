package com.jackeline.testcase.service;

import com.jackeline.testcase.client.CentralClient;
import com.jackeline.testcase.dto.request.PortabilityRequest;
import com.jackeline.testcase.dto.response.PortabilityResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PortabilityServiceTest {

    @Mock
    private CentralClient centralClient;

    @InjectMocks
    private PortabilityService portabilityService;

    private PortabilityRequest request;

    @BeforeEach
    void setUp() {
        var account = new PortabilityRequest.DestinationAccount(
                "001", "1234", "56789", "0"
        );

        request = new PortabilityRequest(
                "BEN001",
                List.of("PARC001", "PARC002"),
                account
        );
    }

    @Test
    void shouldCallCentralOnlyOnceForSameIdempotencyKey() {
        var response = new PortabilityResponse("PROTOCOLO-123");

        when(centralClient.requestPortability(any()))
                .thenReturn(response);

        var firstResponse = portabilityService.requestPortability("key-123", request);
        var secondResponse = portabilityService.requestPortability("key-123", request);

        assertEquals(firstResponse, secondResponse);

        verify(centralClient, times(1)).requestPortability(any());
    }

    @Test
    void shouldAllowNewOperationWithDifferentIdempotencyKey() {
        when(centralClient.requestPortability(any()))
                .thenReturn(new PortabilityResponse("PROTOCOLO-123"))
                .thenReturn(new PortabilityResponse("PROTOCOLO-456"));

        var firstResponse = portabilityService.requestPortability("key-123", request);
        var secondResponse = portabilityService.requestPortability("key-456", request);

        assertNotEquals(firstResponse.protocolo(), secondResponse.protocolo());

        verify(centralClient, times(2)).requestPortability(any());
    }

    @Test
    void shouldRejectSameKeyWithDifferentRequest() {
        when(centralClient.requestPortability(any()))
                .thenReturn(new PortabilityResponse("PROTOCOLO-123"));

        portabilityService.requestPortability("key-123", request);

        var differentRequest = new PortabilityRequest(
                "BEN002",
                List.of("PARC003"),
                request.destinationAccount()
        );

        var exception = assertThrows(
                ResponseStatusException.class,
                () -> portabilityService.requestPortability("key-123", differentRequest)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(centralClient, times(1)).requestPortability(any());
    }
}
