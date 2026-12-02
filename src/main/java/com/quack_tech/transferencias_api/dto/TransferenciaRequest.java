package com.quack_tech.transferencias_api.dto;

import com.quack_tech.transferencias_api.domain.Transferencia;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferenciaRequest(
        @NotBlank(message = "A conta de origem deve ser informada")
        String contaOrigem,

        @NotBlank(message = "A conta de destino deve ser informada")
        String contaDestino,

        @NotNull(message = "O valor da transferência deve ser informado")
        @Positive(message = "O valor da transferência deve ser positivo")
        BigDecimal valor
) {
        public Transferencia toEntity() {
                return new Transferencia(contaOrigem,contaDestino, valor);
        }
}
