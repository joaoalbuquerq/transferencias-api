package com.quack_tech.transferencias_api.controller;

import com.quack_tech.transferencias_api.dto.TransferenciaRequest;
import com.quack_tech.transferencias_api.dto.TransferenciaResponse;
import com.quack_tech.transferencias_api.service.TransferenciaService;
import jakarta.validation.Valid;
import org.slf4j.Logger;          // ✅
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/transferencias")
public class TransferenciaController {

    private static final Logger log = (Logger) LoggerFactory.getLogger(TransferenciaController.class);

    private final TransferenciaService service;

    public TransferenciaController(TransferenciaService service){
        this.service= service;
    }

    @PostMapping
    public ResponseEntity<TransferenciaResponse> criar(@Valid @RequestBody TransferenciaRequest request, @AuthenticationPrincipal Jwt jwt){
        var response = TransferenciaResponse.from(service.criar(request));
        log.info("Transferência: " + response.id() + " criada por: " + jwt.getSubject());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransferenciaResponse> buscar(@PathVariable UUID id){
        return ResponseEntity.ok(TransferenciaResponse.from(service.buscar(id)));
    }

    @PostMapping("/{id}/comprovante")
    public ResponseEntity<?> anexarComprovante(@RequestParam("arquivo")MultipartFile arquivo, @PathVariable UUID id) throws IOException {
        service.anexarComprovante(id,arquivo);

        return ResponseEntity.noContent().build();
    }

}
