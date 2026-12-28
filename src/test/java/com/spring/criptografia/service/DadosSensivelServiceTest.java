package com.spring.criptografia.service;

import com.spring.criptografia.dto.RequisicaoDadosDTO;
import com.spring.criptografia.dto.ResponseDTO;
import com.spring.criptografia.mapper.DadosSensivelMapper;
import com.spring.criptografia.model.DadosSensivel;
import com.spring.criptografia.repository.DadosSensivelRepositoty;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DadosSensivelServiceTest {

    @Mock
    private DadosSensivelRepositoty repository;

    @Mock
    private DadosSensivelMapper mapper;

    @Mock
    private CacheManager cacheManager;

    @Mock
    private Cache cache;

    @InjectMocks
    private DadosSensivelService service;

    @Test
    void buscaTodos_DeveRetornarListaDeResponseDTO() {
        List<DadosSensivel> dados = List.of(new DadosSensivel(1L, "123456", "token123", new BigDecimal("100.00")));
        List<ResponseDTO> dto = List.of(new ResponseDTO(1L, "123456", "token123", new BigDecimal("100.00")));
        when(repository.findAll()).thenReturn(dados);
        when(mapper.paraResponseList(dados)).thenReturn(dto);

        assertEquals(dto, service.BuscaTodos());
        verify(repository).findAll();
        verify(mapper).paraResponseList(dados);
    }

    @Test
    void buscaPorID_DadoExiste_DeveRetornar200() {
        Long id = 1L;
        DadosSensivel dados = new DadosSensivel(id, "123456", "token123", new BigDecimal("100.00"));
        ResponseDTO dto = new ResponseDTO(id, "123456", "token123", new BigDecimal("100.00"));
        when(repository.findById(id)).thenReturn(Optional.of(dados));
        when(mapper.paraResposeDTO(dados)).thenReturn(dto);

        ResponseEntity<ResponseDTO> response = service.buscaPorID(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(dto, response.getBody());
    }

    @Test
    void buscaPorID_DadoNaoExiste_DeveRetornar404() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        ResponseEntity<ResponseDTO> response = service.buscaPorID(99L);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void salvar_DeveMapearEntidadePersistida() {
        RequisicaoDadosDTO requisicao = new RequisicaoDadosDTO("123456", "token123", new BigDecimal("100.00"));
        DadosSensivel entidade = new DadosSensivel(null, "123456", "token123", new BigDecimal("100.00"));
        DadosSensivel salvo = new DadosSensivel(1L, "123456", "token123", new BigDecimal("100.00"));
        ResponseDTO resposta = new ResponseDTO(1L, "123456", "token123", new BigDecimal("100.00"));
        when(mapper.paraDadosSensivel(requisicao)).thenReturn(entidade);
        when(repository.save(entidade)).thenReturn(salvo);
        when(mapper.paraResposeDTO(salvo)).thenReturn(resposta);

        assertEquals(resposta, service.Salvar(requisicao));
        verify(mapper).paraResposeDTO(salvo);
    }

    @Test
    void atualizarDados_Existe_DeveAtualizarEretornar200() {
        Long id = 1L;
        RequisicaoDadosDTO requisicao = new RequisicaoDadosDTO("654321", "token999", new BigDecimal("200.50"));
        DadosSensivel existente = new DadosSensivel(id, "123456", "token123", new BigDecimal("100.00"));
        ResponseDTO resposta = new ResponseDTO(id, "654321", "token999", new BigDecimal("200.50"));
        when(repository.findById(id)).thenReturn(Optional.of(existente));
        when(mapper.paraResposeDTO(existente)).thenReturn(resposta);

        ResponseEntity<ResponseDTO> response = service.AtualizarDados(id, requisicao);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(resposta, response.getBody());
        assertEquals(new BigDecimal("200.50"), existente.getValor());
    }

    @Test
    void atualizarDados_NaoExiste_DeveRetornar404() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        ResponseEntity<ResponseDTO> response = service.AtualizarDados(999L,
                new RequisicaoDadosDTO("x", "y", BigDecimal.ZERO));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void excluirById_Existe_DeveExcluirERetornar200() {
        Long id = 1L;
        when(repository.findById(id)).thenReturn(Optional.of(
                new DadosSensivel(id, "123", "tok", new BigDecimal("10.00"))));
        when(cacheManager.getCache("dados")).thenReturn(cache);

        ResponseEntity<Void> response = service.excluirById(id);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(repository).deleteById(id);
        verify(cache).evict(id);
    }

    @Test
    void excluirById_NaoExiste_DeveRetornar404() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        ResponseEntity<Void> response = service.excluirById(999L);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(repository, never()).deleteById(any());
        verifyNoInteractions(cacheManager);
    }
}
