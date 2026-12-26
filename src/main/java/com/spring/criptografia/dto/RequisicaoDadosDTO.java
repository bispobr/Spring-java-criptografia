package com.spring.criptografia.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RequisicaoDadosDTO(
        @NotBlank String usuarioDocumento,
        @NotBlank String creditoCardToken,
        @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal valor
) {
}
