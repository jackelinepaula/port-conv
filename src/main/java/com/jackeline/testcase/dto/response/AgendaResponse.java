package com.jackeline.testcase.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AgendaResponse(
        String parcelaId,
        String convenioId,
        BigDecimal valor,
        LocalDate dataDesconto,
        String status
) {
}
