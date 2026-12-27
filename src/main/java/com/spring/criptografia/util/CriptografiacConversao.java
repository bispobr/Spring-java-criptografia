package com.spring.criptografia.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.springframework.stereotype.Component;

@Component
@Converter
public class CriptografiacConversao implements AttributeConverter<String, String> {

    private final CriptografiaUtil criptografiaUtil;

    public CriptografiacConversao(CriptografiaUtil criptografiaUtil) {
        this.criptografiaUtil = criptografiaUtil;
    }

    @Override
    public String convertToDatabaseColumn(String atributo) {
        return criptografiaUtil.encripitar(atributo);
    }

    @Override
    public String convertToEntityAttribute(String dadoCriptografado) {
        return criptografiaUtil.descriptografar(dadoCriptografado);
    }
}
