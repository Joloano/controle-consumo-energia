package br.ufsm.energia.dto;

import br.ufsm.energia.model.CategoriaAparelho;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Dados para cadastrar ou atualizar um aparelho")
public record AparelhoRequest(

        @Schema(description = "Nome do aparelho, único dentro da residência", example = "Chuveiro elétrico")
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 2, max = 80, message = "O nome deve ter entre 2 e 80 caracteres")
        String nome,

        @Schema(description = "Potência do aparelho em watts", example = "5500")
        @NotNull(message = "A potência é obrigatória")
        @Positive(message = "A potência deve ser maior que 0")
        @Max(value = 100000, message = "A potência deve ser de no máximo 100000 W")
        Integer potenciaWatts,

        @Schema(description = "Categoria do aparelho", example = "HIGIENE")
        @NotNull(message = "A categoria é obrigatória")
        CategoriaAparelho categoria,

        @Schema(description = "Id da residência onde o aparelho está", example = "1")
        @NotNull(message = "A residência é obrigatória")
        Long residenciaId
) {
}
