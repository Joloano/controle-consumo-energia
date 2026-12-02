package br.ufsm.energia.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Dados para cadastrar ou atualizar uma residência")
public record ResidenciaRequest(

        @Schema(description = "Nome de identificação da residência", example = "Casa da Família Silva")
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 3, max = 80, message = "O nome deve ter entre 3 e 80 caracteres")
        String nome,

        @Schema(description = "Endereço da residência", example = "Rua das Acácias, 120")
        @NotBlank(message = "O endereço é obrigatório")
        @Size(max = 150, message = "O endereço deve ter no máximo 150 caracteres")
        String endereco,

        @Schema(description = "Cidade", example = "Santa Maria")
        @NotBlank(message = "A cidade é obrigatória")
        @Size(max = 80, message = "A cidade deve ter no máximo 80 caracteres")
        String cidade,

        @Schema(description = "Sigla do estado", example = "RS")
        @NotBlank(message = "A UF é obrigatória")
        @Pattern(regexp = "[A-Z]{2}", message = "A UF deve ter 2 letras maiúsculas")
        String uf,

        @Schema(description = "Número de moradores (opcional)", example = "4")
        @Positive(message = "O número de moradores deve ser no mínimo 1")
        Integer numeroMoradores,

        @Schema(description = "Id da tarifa aplicada à residência", example = "1")
        @NotNull(message = "A tarifa é obrigatória")
        Long tarifaId
) {
}
