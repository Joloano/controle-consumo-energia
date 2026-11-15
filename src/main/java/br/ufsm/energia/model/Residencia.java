package br.ufsm.energia.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "residencia")
@Getter
@Setter
@Schema(description = "Residência cujo consumo de energia é controlado")
public class Residencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador da residência (gerado automaticamente)", example = "1")
    private Long id;

    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 3, max = 80, message = "O nome deve ter entre 3 e 80 caracteres")
    @Column(nullable = false, length = 80)
    @Schema(description = "Nome de identificação da residência", example = "Casa da Família Silva", minLength = 3, maxLength = 80)
    private String nome;

    @NotBlank(message = "O endereço é obrigatório")
    @Size(max = 150, message = "O endereço deve ter no máximo 150 caracteres")
    @Column(nullable = false, length = 150)
    @Schema(description = "Endereço da residência", example = "Rua das Acácias, 120", maxLength = 150)
    private String endereco;

    @NotBlank(message = "A cidade é obrigatória")
    @Size(max = 80, message = "A cidade deve ter no máximo 80 caracteres")
    @Column(nullable = false, length = 80)
    @Schema(description = "Cidade", example = "Santa Maria", maxLength = 80)
    private String cidade;

    @NotBlank(message = "A UF é obrigatória")
    @Pattern(regexp = "[A-Z]{2}", message = "A UF deve ter 2 letras maiúsculas")
    @Column(nullable = false, length = 2)
    @Schema(description = "Sigla do estado", example = "RS", minLength = 2, maxLength = 2)
    private String uf;

    @Min(value = 1, message = "O número de moradores deve ser no mínimo 1")
    @Column(name = "numero_moradores")
    @Schema(description = "Número de moradores (opcional)", example = "4", minimum = "1")
    private Integer numeroMoradores;

    @NotNull(message = "A tarifa é obrigatória")
    @ManyToOne(optional = false)
    @JoinColumn(name = "tarifa_id", nullable = false)
    @Schema(description = "Tarifa aplicada à residência. No cadastro e na atualização basta informar o id.")
    private Tarifa tarifa;
}
