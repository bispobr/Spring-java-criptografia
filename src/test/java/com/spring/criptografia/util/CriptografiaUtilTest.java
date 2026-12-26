package com.spring.criptografia.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CriptografiaUtilTest {

    private static final String TEST_KEY = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";
    private CriptografiaUtil criptografiaUtil;

    @BeforeEach
    void setup() {
        criptografiaUtil = new CriptografiaUtil(TEST_KEY);
    }

    @Test
    void deveCriptografarEDescriptografarTexto() {
        String original = "documento sensível çã";
        String criptografado = criptografiaUtil.encripitar(original);

        assertNotEquals(original, criptografado);
        assertTrue(criptografado.startsWith("v1:"));
        assertEquals(original, criptografiaUtil.descriptografar(criptografado));
    }

    @Test
    void deveGerarCifrasDiferentesParaMesmoTexto() {
        String primeira = criptografiaUtil.encripitar("mesmo conteúdo");
        String segunda = criptografiaUtil.encripitar("mesmo conteúdo");

        assertNotEquals(primeira, segunda);
        assertEquals("mesmo conteúdo", criptografiaUtil.descriptografar(primeira));
        assertEquals("mesmo conteúdo", criptografiaUtil.descriptografar(segunda));
    }

    @Test
    void deveRejeitarConteudoAdulterado() {
        String criptografado = criptografiaUtil.encripitar("conteúdo protegido");
        int position = criptografado.length() - 3;
        char replacement = criptografado.charAt(position) == 'A' ? 'B' : 'A';
        String adulterado = criptografado.substring(0, position) + replacement
                + criptografado.substring(position + 1);

        assertThrows(IllegalArgumentException.class,
                () -> criptografiaUtil.descriptografar(adulterado));
    }

    @Test
    void deveRejeitarChaveComTamanhoInvalido() {
        assertThrows(IllegalStateException.class, () -> new CriptografiaUtil("YWJj"));
    }
}
