package br.ufsm.energia.dto;

import br.ufsm.energia.model.BandeiraTarifaria;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Estimativa da conta de energia de uma residência em um mês")
public record EstimativaConta(

        @Schema(description = "Identificador da residência", example = "1")
        Long residenciaId,

        @Schema(description = "Nome da residência", example = "Casa da Família Silva")
        String residencia,

        @Schema(description = "Mês da estimativa", example = "11")
        int mes,

        @Schema(description = "Ano da estimativa", example = "2026")
        int ano,

        @Schema(description = "Nome da tarifa aplicada", example = "RGE Sul - Residencial B1")
        String tarifa,

        @Schema(description = "Bandeira tarifária vigente", example = "AMARELA")
        BandeiraTarifaria bandeira,

        @Schema(description = "Valor do kWh em reais, sem o adicional", example = "0.85000")
        BigDecimal valorKwh,

        @Schema(description = "Adicional da bandeira em reais por kWh", example = "0.01885")
        BigDecimal adicionalBandeira,

        @Schema(description = "Consumo total do mês em kWh", example = "42.000")
        BigDecimal consumoTotalKwh,

        @Schema(description = "Valor da energia consumida (consumo × valor do kWh)", example = "35.70")
        BigDecimal valorEnergia,

        @Schema(description = "Valor do adicional da bandeira (consumo × adicional)", example = "0.79")
        BigDecimal valorAdicionalBandeira,

        @Schema(description = "Valor total estimado da conta em reais", example = "36.49")
        BigDecimal valorTotal,

        @Schema(description = "Detalhamento por aparelho, do maior para o menor consumo")
        List<ItemEstimativa> itens
) {
}
