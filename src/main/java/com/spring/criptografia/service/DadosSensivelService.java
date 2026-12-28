package com.spring.criptografia.service;

import com.spring.criptografia.dto.RequisicaoDadosDTO;
import com.spring.criptografia.dto.ResponseDTO;
import com.spring.criptografia.mapper.DadosSensivelMapper;
import com.spring.criptografia.model.DadosSensivel;
import com.spring.criptografia.repository.DadosSensivelRepositoty;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class DadosSensivelService {

    @Autowired
    private DadosSensivelRepositoty dadosSensivelRepositoty;

    @Autowired
    DadosSensivelMapper mapper;

    @Autowired
    private CacheManager cacheManager;

    public List<ResponseDTO> BuscaTodos() {
        log.info("Listando todos os dados");
        return mapper.paraResponseList(dadosSensivelRepositoty.findAll());
    }

    @Cacheable(value = "dados", key = "#id")
    public ResponseEntity<ResponseDTO> buscaPorID(Long id) {
        Optional<DadosSensivel> busca = dadosSensivelRepositoty.findById(id);
        if (busca.isPresent()) {
            DadosSensivel dados = busca.get();
            log.info("Dados encontrados");
            return ResponseEntity.ok(mapper.paraResposeDTO(dados));
        }
        log.info("Dados não encontrados");
        return ResponseEntity.notFound().build();
    }

    public ResponseDTO Salvar(RequisicaoDadosDTO data) {
        DadosSensivel dados = mapper.paraDadosSensivel(data);
        log.info("Salvando dados sensíveis");
        DadosSensivel dadosSalvos = dadosSensivelRepositoty.save(dados);
        return mapper.paraResposeDTO(dadosSalvos);
    }

    @Transactional
    @CachePut(value = "dados", key = "#id")
    public ResponseEntity<ResponseDTO> AtualizarDados(Long id, RequisicaoDadosDTO requisicao) {
        Optional<DadosSensivel> busca = dadosSensivelRepositoty.findById(id);
        if (busca.isPresent()) {
            DadosSensivel dadosAtualizados = busca.get();
            dadosAtualizados.setUsuarioDocumento(requisicao.usuarioDocumento());
            dadosAtualizados.setCreditoCardToken(requisicao.creditoCardToken());
            dadosAtualizados.setValor(requisicao.valor());
            log.info("Dados de id {} atualizados com sucesso", id);
            return ResponseEntity.ok(mapper.paraResposeDTO(dadosAtualizados));
        }
        log.info("Dados de id {} não encontrados", id);
        return ResponseEntity.notFound().build();
    }

    @Transactional
    public ResponseEntity<Void> excluirById(Long id) {
        Optional<DadosSensivel> dados = dadosSensivelRepositoty.findById(id);
        if (dados.isPresent()) {
            dadosSensivelRepositoty.deleteById(id);
            invalidarCacheAposCommit(id);
            log.info("Dados de id {} removidos com sucesso", id);
            return ResponseEntity.ok().build();
        }
        log.info("Dados de id {} não encontrados", id);
        return ResponseEntity.notFound().build();
    }

    private void invalidarCacheAposCommit(Long id) {
        Runnable invalidar = () -> {
            Cache cache = cacheManager.getCache("dados");
            if (cache != null) {
                cache.evict(id);
            }
        };

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    invalidar.run();
                }
            });
        } else {
            invalidar.run();
        }
    }
}
