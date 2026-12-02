package br.ufsm.energia.dto;

import br.ufsm.energia.model.BandeiraTarifaria;
import br.ufsm.energia.model.Tarifa;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Tarifa devolvida pela API")
public record TarifaResponse(

        @Schema(description = "Identificador da tarifa", example = "1")
        Long id,

        @Schema(description = "Nome da tarifa", example = "RGE Sul - Residencial B1")
        String nome,

        @Schema(description = "Valor do kWh em reais, sem o adicional de bandeira", example = "0.85000")
        BigDecimal valorKwh,

        @Schema(description = "Bandeira tarifária vigente", example = "AMARELA")
        BandeiraTarifaria bandeira,

        @Schema(description = "Adicional em reais por kWh cobrado pela bandeira", example = "0.01885")
        BigDecimal adicionalBandeira
) {
    public TarifaResponse(Tarifa tarifa) {
        this(tarifa.getId(), tarifa.getNome(), tarifa.getValorKwh(), tarifa.getBandeira(),
                tarifa.getAdicionalBandeira());
    }
}
