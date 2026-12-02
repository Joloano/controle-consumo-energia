package br.ufsm.energia.dto;

import br.ufsm.energia.model.BandeiraTarifaria;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Dados para cadastrar ou atualizar uma tarifa")
public record TarifaRequest(

        @Schema(description = "Nome único da tarifa", example = "RGE Sul - Residencial B1")
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 3, max = 80, message = "O nome deve ter entre 3 e 80 caracteres")
        String nome,

        @Schema(description = "Valor do kWh em reais, sem o adicional de bandeira", example = "0.85")
        @NotNull(message = "O valor do kWh é obrigatório")
        @Positive(message = "O valor do kWh deve ser maior que 0")
        @Digits(integer = 5, fraction = 5, message = "O valor do kWh deve ter no máximo 5 casas decimais")
        BigDecimal valorKwh,

        @Schema(description = "Bandeira tarifária vigente", example = "AMARELA")
        @NotNull(message = "A bandeira é obrigatória")
        BandeiraTarifaria bandeira,

        @Schema(description = "Adicional em reais por kWh cobrado pela bandeira (0 para a VERDE)", example = "0.01885")
        @NotNull(message = "O adicional da bandeira é obrigatório")
        @PositiveOrZero(message = "O adicional da bandeira deve ser maior ou igual a 0")
        @Digits(integer = 5, fraction = 5, message = "O adicional da bandeira deve ter no máximo 5 casas decimais")
        BigDecimal adicionalBandeira
) {
}
