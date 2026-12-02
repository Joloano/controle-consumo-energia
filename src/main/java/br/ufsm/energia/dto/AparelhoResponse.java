package br.ufsm.energia.dto;

import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.model.CategoriaAparelho;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Aparelho devolvido pela API")
public record AparelhoResponse(

        @Schema(description = "Identificador do aparelho", example = "1")
        Long id,

        @Schema(description = "Nome do aparelho", example = "Chuveiro elétrico")
        String nome,

        @Schema(description = "Potência em watts", example = "5500")
        Integer potenciaWatts,

        @Schema(description = "Categoria do aparelho", example = "HIGIENE")
        CategoriaAparelho categoria,

        @Schema(description = "Id da residência", example = "1")
        Long residenciaId,

        @Schema(description = "Nome da residência", example = "Casa da Família Silva")
        String residenciaNome
) {
    public AparelhoResponse(Aparelho aparelho) {
        this(aparelho.getId(), aparelho.getNome(), aparelho.getPotenciaWatts(), aparelho.getCategoria(),
                aparelho.getResidencia().getId(), aparelho.getResidencia().getNome());
    }
}
