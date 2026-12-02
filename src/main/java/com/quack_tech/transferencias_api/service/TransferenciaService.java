package com.quack_tech.transferencias_api.service;

import com.quack_tech.transferencias_api.domain.Transferencia;
import com.quack_tech.transferencias_api.dto.TransferenciaRequest;
import com.quack_tech.transferencias_api.infra.exceptions.TransferenciaNaoEncontradaException;
import com.quack_tech.transferencias_api.repository.TransferenciaRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TransferenciaService {

    private final TransferenciaRepository repository;

    public TransferenciaService(TransferenciaRepository repository){
        this.repository = repository;
    }

    public Transferencia criar(TransferenciaRequest request) {
        return repository.save(request.toEntity());
    }

    public Transferencia buscar(UUID id){
        return repository.findById(id).orElseThrow( () -> new TransferenciaNaoEncontradaException(id));
    }
}
