package com.jackeline.testcase.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AuthorizationRequest(
        @NotBlank String beneficiarioId
) {}
