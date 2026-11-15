package br.ufsm.energia.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Consumo de um aparelho dentro do mês da estimativa")
public record ItemEstimativa(

        @Schema(description = "Identificador do aparelho", example = "1")
        Long aparelhoId,

        @Schema(description = "Nome do aparelho", example = "Chuveiro elétrico")
        String aparelho,

        @Schema(description = "Potência do aparelho em watts", example = "5500")
        Integer potenciaWatts,

        @Schema(description = "Total de horas de uso no mês", example = "2.00")
        BigDecimal horasUso,

        @Schema(description = "Consumo no mês em kWh (potência × horas ÷ 1000)", example = "11.000")
        BigDecimal consumoKwh,

        @Schema(description = "Custo estimado do aparelho em reais, já com o adicional da bandeira", example = "9.56")
        BigDecimal custoEstimado
) {
}
