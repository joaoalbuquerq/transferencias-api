package com.quack_tech.transferencias_api.infra.exceptions;

import java.util.UUID;

public class TransferenciaNaoEncontradaException extends RuntimeException{

    public TransferenciaNaoEncontradaException(UUID id){
        super(STR."Transferencia não encontrada com o id: \{id}");
    }
}
