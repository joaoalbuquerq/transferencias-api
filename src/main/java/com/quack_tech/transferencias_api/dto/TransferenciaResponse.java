package com.quack_tech.transferencias_api.dto;

import com.quack_tech.transferencias_api.domain.Transferencia;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferenciaResponse(
        UUID id,
        String contaOrigem,
        String contaDestino,
        BigDecimal valor,
        Instant criadaEm,
        boolean temComprovante
) implements Serializable {

    public static TransferenciaResponse from(Transferencia t) {
        return new TransferenciaResponse(t.getId(), t.getContaOrigem(), t.getContaDestino(), t.getValor(), t.getCriadoEm(), t.getComprovanteKey() != null);
    }

}
