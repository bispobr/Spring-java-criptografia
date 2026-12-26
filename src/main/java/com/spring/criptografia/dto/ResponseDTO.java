package com.spring.criptografia.dto;

import java.math.BigDecimal;

public record ResponseDTO(long id, String usuarioDocumento, String creditoCardToken, BigDecimal valor) {
}
