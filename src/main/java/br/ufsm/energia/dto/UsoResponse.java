package br.ufsm.energia.dto;

import br.ufsm.energia.model.Uso;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Uso de aparelho devolvido pela API")
public record UsoResponse(

        @Schema(description = "Identificador do uso", example = "1")
        Long id,

        @Schema(description = "Id do aparelho", example = "1")
        Long aparelhoId,

        @Schema(description = "Nome do aparelho", example = "Chuveiro elétrico")
        String aparelhoNome,

        @Schema(description = "Dia do uso", example = "2026-11-10")
        LocalDate data,

        @Schema(description = "Horas de uso no dia", example = "1.50")
        BigDecimal horas,

        @Schema(description = "Observação", example = "Banhos da família")
        String observacao
) {
    public UsoResponse(Uso uso) {
        this(uso.getId(), uso.getAparelho().getId(), uso.getAparelho().getNome(), uso.getData(),
                uso.getHoras(), uso.getObservacao());
    }
}
