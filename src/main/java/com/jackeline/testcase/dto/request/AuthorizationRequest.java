package com.jackeline.testcase.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AuthorizationRequest(
        @NotBlank(message = "O identificador do beneficiário é obrigatório")
        String beneficiarioId)
{}
