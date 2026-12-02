package com.quack_tech.transferencias_api.controller;

import com.quack_tech.transferencias_api.dto.TransferenciaRequest;
import com.quack_tech.transferencias_api.dto.TransferenciaResponse;
import com.quack_tech.transferencias_api.service.TransferenciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/transferencias")
public class TransferenciaController {


    private final TransferenciaService service;

    public TransferenciaController(TransferenciaService service){
        this.service= service;
    }

    @PostMapping
    public ResponseEntity<TransferenciaResponse> criar(@Valid @RequestBody TransferenciaRequest request){
        var response = TransferenciaResponse.from(service.criar(request));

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

}
