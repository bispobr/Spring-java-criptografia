package com.spring.criptografia.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.criptografia.dto.RequisicaoDadosDTO;
import com.spring.criptografia.dto.ResponseDTO;
import com.spring.criptografia.service.DadosSensivelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class DadosSensivelControllerTest {

    @Mock
    private DadosSensivelService service;

    @InjectMocks
    private DadosSensivelController controller;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void listarTodos_DeveRetornar200ComLista() throws Exception {
        when(service.BuscaTodos()).thenReturn(List.of(
                new ResponseDTO(1L, "123", "tok", new BigDecimal("10.00"))));
        mockMvc.perform(get("/dados-sensivel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].valor").value(10.00));
    }

    @Test
    void listarPorId_DeveRetornar200() throws Exception {
        when(service.buscaPorID(1L)).thenReturn(ResponseEntity.ok(
                new ResponseDTO(1L, "123", "tok", new BigDecimal("10.00"))));
        mockMvc.perform(get("/dados-sensivel/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void listarPorId_NaoEncontrado_DeveRetornar404() throws Exception {
        when(service.buscaPorID(99L)).thenReturn(ResponseEntity.notFound().build());
        mockMvc.perform(get("/dados-sensivel/99")).andExpect(status().isNotFound());
    }

    @Test
    void criar_DeveRetornar201() throws Exception {
        RequisicaoDadosDTO requisicao = new RequisicaoDadosDTO("123", "tok", new BigDecimal("10.25"));
        when(service.Salvar(any())).thenReturn(
                new ResponseDTO(1L, "123", "tok", new BigDecimal("10.25")));
        mockMvc.perform(post("/dados-sensivel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.valor").value(10.25));
    }

    @Test
    void atualizar_DeveRetornar200() throws Exception {
        RequisicaoDadosDTO requisicao = new RequisicaoDadosDTO("123", "tok", new BigDecimal("20.50"));
        when(service.AtualizarDados(1L, requisicao)).thenReturn(ResponseEntity.ok(
                new ResponseDTO(1L, "123", "tok", new BigDecimal("20.50"))));
        mockMvc.perform(put("/dados-sensivel/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(20.50));
    }

    @Test
    void atualizar_NaoEncontrado_DeveRetornar404() throws Exception {
        RequisicaoDadosDTO requisicao = new RequisicaoDadosDTO("123", "tok", new BigDecimal("20.50"));
        when(service.AtualizarDados(99L, requisicao)).thenReturn(ResponseEntity.notFound().build());
        mockMvc.perform(put("/dados-sensivel/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requisicao)))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluir_DeveRetornar200() throws Exception {
        when(service.excluirById(1L)).thenReturn(ResponseEntity.ok().build());
        mockMvc.perform(delete("/dados-sensivel/1")).andExpect(status().isOk());
    }

    @Test
    void excluir_NaoEncontrado_DeveRetornar404() throws Exception {
        when(service.excluirById(99L)).thenReturn(ResponseEntity.notFound().build());
        mockMvc.perform(delete("/dados-sensivel/99")).andExpect(status().isNotFound());
    }
}
