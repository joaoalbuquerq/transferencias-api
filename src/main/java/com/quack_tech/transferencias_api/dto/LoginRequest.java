package com.quack_tech.transferencias_api.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "o login tem que ser informado")
        String login,
        @NotBlank(message = "a senha deve ser informada")
        String senha
) {
}
