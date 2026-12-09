package com.jackeline.testcase.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PortabilityRequest(

        @NotBlank(message = "O beneficiário é obrigatório")
        String beneficiarioId,

        @NotEmpty(message = "Selecione ao menos uma parcela")
        List<@NotBlank(message = "O identificador da parcela é obrigatório") String> parcelasIds,

        @NotNull(message = "A conta de destino é obrigatória")
        @Valid
        DestinationAccount destinationAccount

) {
    public record DestinationAccount(

            @NotBlank(message = "O banco é obrigatório")
            String banco,

            @NotBlank(message = "A agência é obrigatória")
            String agencia,

            @NotBlank(message = "A conta é obrigatória")
            String conta,

            @NotBlank(message = "O dígito é obrigatório")
            String digito

    ) {}
}