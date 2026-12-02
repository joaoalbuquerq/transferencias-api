package com.quack_tech.transferencias_api.dto.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferenciaEnviadaEvent(
        UUID id,
        String contaOrigem,
        String contaDestino,
        BigDecimal valor,
        Instant criadaEm
) {
}
