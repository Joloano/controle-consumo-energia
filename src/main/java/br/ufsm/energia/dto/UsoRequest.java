package br.ufsm.energia.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Dados para registrar ou atualizar um uso de aparelho")
public record UsoRequest(

        @Schema(description = "Id do aparelho utilizado", example = "1")
        @NotNull(message = "O aparelho é obrigatório")
        Long aparelhoId,

        @Schema(description = "Dia em que o aparelho foi usado", example = "2026-11-10")
        @NotNull(message = "A data é obrigatória")
        @PastOrPresent(message = "A data do uso não pode ser futura")
        LocalDate data,

        @Schema(description = "Horas de uso no dia (1.5 = 1h30min)", example = "1.5")
        @NotNull(message = "As horas de uso são obrigatórias")
        @Positive(message = "As horas de uso devem ser maiores que 0")
        @DecimalMax(value = "24", message = "As horas de uso não podem passar de 24 por dia")
        @Digits(integer = 2, fraction = 2, message = "As horas de uso devem ter no máximo 2 casas decimais")
        BigDecimal horas,

        @Schema(description = "Observação livre (opcional)", example = "Banhos da família")
        @Size(max = 200, message = "A observação deve ter no máximo 200 caracteres")
        String observacao
) {
}
