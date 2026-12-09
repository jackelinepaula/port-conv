package com.jackeline.testcase.dto.request;

import java.util.List;

public record PortabilityRequest(
        String beneficiarioId,
        List<String> parcelasIds,
        DestinationAccount destinationAccount
) {
    public record DestinationAccount(
            String banco,
            String agencia,
            String conta,
            String digito
    ) {}
}