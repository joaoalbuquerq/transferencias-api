package com.quack_tech.transferencias_api.dto;

import jakarta.validation.constraints.NotBlank;

public record TransferenciaRequst(
        @NotBlank
        String contaOrigem,


) {
}
