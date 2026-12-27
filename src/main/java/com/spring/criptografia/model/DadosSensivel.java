package com.spring.criptografia.model;

import com.spring.criptografia.util.CriptografiacConversao;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "Tb_dados_sensivel")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DadosSensivel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Convert(converter = CriptografiacConversao.class)
    @Column(name = "usuario_documento", nullable = false, length = 512)
    private String usuarioDocumento;

    @Convert(converter = CriptografiacConversao.class)
    @Column(name = "credito_card_token", nullable = false, length = 512)
    private String creditoCardToken;

    @Column(name = "valor_credito", nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;
}
