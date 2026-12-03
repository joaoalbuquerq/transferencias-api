package com.quack_tech.transferencias_api.service;

import com.quack_tech.transferencias_api.domain.Transferencia;
import com.quack_tech.transferencias_api.dto.TransferenciaRequest;
import com.quack_tech.transferencias_api.dto.events.TransferenciaEnviadaEvent;
import com.quack_tech.transferencias_api.infra.exceptions.TransferenciaNaoEncontradaException;
import com.quack_tech.transferencias_api.repository.TransferenciaRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

@Service
public class TransferenciaService {

    private final TransferenciaRepository repository;
    private final String TOPICO = "transferencias.criadas";

    private final KafkaTemplate<String,TransferenciaEnviadaEvent> kafkaTemplate;
    private static final Logger log = (Logger) LoggerFactory.getLogger(TransferenciaService.class);

    @Value("${app.s3.bucket}")
    private String bucket;
    private final S3Client s3;
    private final S3Presigner presigner;

    public TransferenciaService(TransferenciaRepository repository,
                                KafkaTemplate<String,TransferenciaEnviadaEvent> kafkaTemplate,
                                S3Client s3, S3Presigner presigner){
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
        this.s3=s3;
        this.presigner = presigner;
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

    @Transactional
    @CacheEvict(value = "transferencias", key = "#id")
    public void anexarComprovante(UUID id, MultipartFile arquivo) throws IOException {

        var transferencia = buscar(id);

        String nome = Optional.ofNullable(arquivo.getOriginalFilename()).orElse("arquivo").replaceAll("[^a-zA-Z0-9.\\-]", "_");
        String key = "comprovantes/" + id + "/" + UUID.randomUUID() + "-" + nome;

        s3.putObject(
                PutObjectRequest.builder().bucket(bucket).key(key).contentType(arquivo.getContentType()).build(),
                RequestBody.fromInputStream(arquivo.getInputStream(), arquivo.getSize()));

        transferencia.setComprovanteKey(key);
        repository.save(transferencia);
    }
}
