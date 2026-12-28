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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Reproduz a configuração padrão da aplicação: Flyway habilitado e
 * Hibernate ddl-auto=update. Somente o banco H2 e a chave sintética
 * são isolados para o teste; nenhum perfil de teste é ativado.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:cache-default-profile;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=update",
        "app.crypto.key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="
})
@AutoConfigureMockMvc
class DadosSensivelCacheDefaultConfigurationIntegrationTest {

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
    void excluirRegistroDeveInvalidarCacheComConfiguracaoPadrao() throws Exception {
        String payload = """
                {
                    "usuarioDocumento": "DOC-SINTETICO-CONFIG-PADRAO",
                    "creditoCardToken": "TOKEN-SINTETICO-CONFIG-PADRAO",
                    "valor": 321.45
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
