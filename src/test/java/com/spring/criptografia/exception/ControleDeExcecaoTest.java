package com.spring.criptografia.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ControleDeExcecaoTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(new EndpointDeTeste())
                .setControllerAdvice(new ControleDeExcecao())
                .build();
    }

    @Test
    void recursoInexistente_DevePreservarHttp404() throws Exception {
        mockMvc.perform(get("/recurso-inexistente"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Recurso não encontrado."));
    }

    @Test
    void excecaoNaoTratada_DevePreservarHttp500Generico() throws Exception {
        mockMvc.perform(get("/erro-interno"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Erro interno ao processar a requisição."));
    }

    @RestController
    static class EndpointDeTeste {

        @GetMapping("/recurso-inexistente")
        void recursoInexistente() throws NoResourceFoundException {
            throw new NoResourceFoundException(HttpMethod.GET, "/recurso-inexistente");
        }

        @GetMapping("/erro-interno")
        void erroInterno() {
            throw new IllegalStateException("Falha sintética para teste.");
        }
    }
}
