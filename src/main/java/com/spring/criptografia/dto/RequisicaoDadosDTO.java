package com.spring.criptografia.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RequisicaoDadosDTO(
        @NotBlank @Size(max = 353) String usuarioDocumento,
        @NotBlank @Size(max = 353) String creditoCardToken,
        @NotNull @DecimalMin("0.00") @Digits(integer = 17, fraction = 2) BigDecimal valor
) {
}
