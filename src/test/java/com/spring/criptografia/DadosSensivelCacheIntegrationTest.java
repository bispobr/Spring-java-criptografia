package com.spring.criptografia;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DadosSensivelCacheIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void limparCache() {
        Cache cache = cacheManager.getCache("dados");
        assertNotNull(cache, "O cache 'dados' deve estar configurado.");
        cache.clear();
    }

    @Test
    void excluirRegistroDeveInvalidarCacheSomenteAposCommit() throws Exception {
        String payload = """
                {
                    "usuarioDocumento": "DOC-SINTETICO-TESTE-CACHE",
                    "creditoCardToken": "TOKEN-SINTETICO-TESTE-CACHE",
                    "valor": 123.45
                }
                """;

        MvcResult postResult = mockMvc.perform(post("/dados-sensivel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode response = objectMapper.readTree(postResult.getResponse().getContentAsString());
        assertNotNull(response.get("id"), "A resposta do POST deve conter o identificador.");
        assertTrue(response.get("id").isIntegralNumber(), "O identificador deve ser inteiro.");
        long id = response.get("id").asLong();
        assertTrue(id > 0, "O identificador deve ser positivo.");

        Cache cache = cacheManager.getCache("dados");
        assertNotNull(cache);

        mockMvc.perform(get("/dados-sensivel/{id}", id))
                .andExpect(status().isOk());

        assertNotNull(cache.get(id), "O GET deve preencher o cache do registro.");

        mockMvc.perform(delete("/dados-sensivel/{id}", id))
                .andExpect(status().isOk());

        assertNull(cache.get(id), "O cache deve ser invalidado depois do commit da exclusão.");

        mockMvc.perform(get("/dados-sensivel/{id}", id))
                .andExpect(status().isNotFound());
    }
}
