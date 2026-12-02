package br.ufsm.energia.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais para fazer login")
public record LoginRequest(

        @Schema(description = "Login do usuário", example = "admin")
        @NotBlank(message = "O login é obrigatório")
        String login,

        @Schema(description = "Senha do usuário", example = "admin123")
        @NotBlank(message = "A senha é obrigatória")
        String senha
) {
}
