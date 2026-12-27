package com.spring.criptografia.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

@Component
public class CriptografiaUtil {

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final String FORMAT_VERSION = "v1:";
    private static final int KEY_LENGTH_BYTES = 32;
    private static final int NONCE_LENGTH_BYTES = 12;
    private static final int TAG_LENGTH_BITS = 128;

    private final SecretKeySpec secretKey;
    private final SecureRandom secureRandom = new SecureRandom();

    public CriptografiaUtil(@Value("${app.crypto.key}") String encodedKey) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(encodedKey);
            if (keyBytes.length != KEY_LENGTH_BYTES) {
                throw new IllegalArgumentException("A chave de criptografia deve conter 256 bits.");
            }
            this.secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
            Arrays.fill(keyBytes, (byte) 0);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "A configuração app.crypto.key deve conter uma chave AES-256 válida em Base64.", exception);
        }
    }

    public String encripitar(String dados) {
        if (dados == null) {
            return null;
        }

        byte[] nonce = new byte[NONCE_LENGTH_BYTES];
        secureRandom.nextBytes(nonce);

        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH_BITS, nonce));
            byte[] encrypted = cipher.doFinal(dados.getBytes(StandardCharsets.UTF_8));

            byte[] payload = new byte[nonce.length + encrypted.length];
            System.arraycopy(nonce, 0, payload, 0, nonce.length);
            System.arraycopy(encrypted, 0, payload, nonce.length, encrypted.length);
            return FORMAT_VERSION + Base64.getEncoder().encodeToString(payload);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Falha ao criptografar os dados.", exception);
        }
    }

    public String descriptografar(String dadosCriptografados) {
        if (dadosCriptografados == null) {
            return null;
        }
        if (!dadosCriptografados.startsWith(FORMAT_VERSION)) {
            throw new IllegalArgumentException("Formato de dado criptografado não suportado.");
        }

        try {
            byte[] payload = Base64.getDecoder().decode(dadosCriptografados.substring(FORMAT_VERSION.length()));
            if (payload.length <= NONCE_LENGTH_BYTES) {
                throw new IllegalArgumentException("Conteúdo criptografado inválido.");
            }

            byte[] nonce = Arrays.copyOfRange(payload, 0, NONCE_LENGTH_BYTES);
            byte[] encrypted = Arrays.copyOfRange(payload, NONCE_LENGTH_BYTES, payload.length);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(TAG_LENGTH_BITS, nonce));
            return new String(cipher.doFinal(encrypted), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException exception) {
            throw new IllegalArgumentException("Não foi possível autenticar ou descriptografar os dados.", exception);
        }
    }
}
