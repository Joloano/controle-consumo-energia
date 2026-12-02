package br.ufsm.energia.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Token JWT gerado no login")
public record TokenResponse(

        @Schema(description = "Envie no header Authorization: Bearer <token>",
                example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...")
        String token,

        @Schema(description = "Tipo do token", example = "Bearer")
        String tipo
) {
    public TokenResponse(String token) {
        this(token, "Bearer");
    }
}
