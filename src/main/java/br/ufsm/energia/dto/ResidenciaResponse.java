package br.ufsm.energia.dto;

import br.ufsm.energia.model.BandeiraTarifaria;
import br.ufsm.energia.model.Residencia;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Residência devolvida pela API")
public record ResidenciaResponse(

        @Schema(description = "Identificador da residência", example = "1")
        Long id,

        @Schema(description = "Nome da residência", example = "Casa da Família Silva")
        String nome,

        @Schema(description = "Endereço", example = "Rua das Acácias, 120")
        String endereco,

        @Schema(description = "Cidade", example = "Santa Maria")
        String cidade,

        @Schema(description = "Sigla do estado", example = "RS")
        String uf,

        @Schema(description = "Número de moradores", example = "4")
        Integer numeroMoradores,

        @Schema(description = "Id da tarifa aplicada", example = "1")
        Long tarifaId,

        @Schema(description = "Nome da tarifa aplicada", example = "RGE Sul - Residencial B1")
        String tarifaNome,

        @Schema(description = "Bandeira vigente na tarifa", example = "AMARELA")
        BandeiraTarifaria bandeira
) {
    public ResidenciaResponse(Residencia residencia) {
        this(residencia.getId(), residencia.getNome(), residencia.getEndereco(), residencia.getCidade(),
                residencia.getUf(), residencia.getNumeroMoradores(), residencia.getTarifa().getId(),
                residencia.getTarifa().getNome(), residencia.getTarifa().getBandeira());
    }
}
