package com.quack_tech.transferencias_api.service;

import com.quack_tech.transferencias_api.controller.TransferenciaController;
import com.quack_tech.transferencias_api.domain.Transferencia;
import com.quack_tech.transferencias_api.dto.TransferenciaRequest;
import com.quack_tech.transferencias_api.dto.events.TransferenciaEnviadaEvent;
import com.quack_tech.transferencias_api.infra.exceptions.TransferenciaNaoEncontradaException;
import com.quack_tech.transferencias_api.repository.TransferenciaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TransferenciaService {

    private final TransferenciaRepository repository;
    private final String TOPICO = "transferencias.criadas";

    private final KafkaTemplate<String,TransferenciaEnviadaEvent> kafkaTemplate;
    private static final Logger log = (Logger) LoggerFactory.getLogger(TransferenciaService.class);

    public TransferenciaService(TransferenciaRepository repository,
                                KafkaTemplate<String,TransferenciaEnviadaEvent> kafkaTemplate){
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    public Transferencia criar(TransferenciaRequest request) {
        var transferencia = repository.save(request.toEntity());
        publicarEvento(transferencia);
        return transferencia;
    }

    @Cacheable(value = "transferencias", key = "#id")
    public Transferencia buscar(UUID id){
        return repository.findById(id).orElseThrow( () -> new TransferenciaNaoEncontradaException(id));
    }

    private void publicarEvento(Transferencia transferencia){
        var evento = new TransferenciaEnviadaEvent(transferencia.getId(), transferencia.getContaOrigem(),
                transferencia.getContaDestino(), transferencia.getValor(), transferencia.getCriadoEm());

        kafkaTemplate.send(TOPICO, evento.contaOrigem(),evento)
                .whenComplete((resultado, erro) -> {
                    if (erro != null) {
                        log.error("Falha ao publicar a transferência {}", evento.id(), erro);
                        return;
                    }
                    var metadata = resultado.getRecordMetadata();
                    log.info("Evento publicado: partição={}, offset={}", metadata.partition(), metadata.offset());
                });
    }

    @KafkaListener(topics = TOPICO, groupId = "notificacao")
    public void notificar(TransferenciaEnviadaEvent evento) {
        log.info("Notificação enviada: transferência {} de R$ {}", evento.id(), evento.valor());
    }

    @KafkaListener(topics = TOPICO, groupId = "auditoria")
    public void auditar(TransferenciaEnviadaEvent evento) {
        log.info("Auditoria registrou: transferência {} de R$ {}", evento.id(), evento.valor());
    }
}
