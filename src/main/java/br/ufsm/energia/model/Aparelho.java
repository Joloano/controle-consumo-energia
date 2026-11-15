package br.ufsm.energia.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "aparelho")
@Getter
@Setter
@Schema(description = "Aparelho elétrico de uma residência")
public class Aparelho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador do aparelho (gerado automaticamente)", example = "1")
    private Long id;

    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 2, max = 80, message = "O nome deve ter entre 2 e 80 caracteres")
    @Column(nullable = false, length = 80)
    @Schema(description = "Nome do aparelho, único dentro da residência", example = "Chuveiro elétrico", minLength = 2, maxLength = 80)
    private String nome;

    @NotNull(message = "A potência é obrigatória")
    @Min(value = 1, message = "A potência deve ser maior que 0")
    @Max(value = 100000, message = "A potência deve ser de no máximo 100000 W")
    @Column(name = "potencia_watts", nullable = false)
    @Schema(description = "Potência do aparelho em watts", example = "5500", minimum = "1", maximum = "100000")
    private Integer potenciaWatts;

    @NotNull(message = "A categoria é obrigatória")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Schema(description = "Categoria do aparelho", example = "HIGIENE")
    private CategoriaAparelho categoria;

    @NotNull(message = "A residência é obrigatória")
    @ManyToOne(optional = false)
    @JoinColumn(name = "residencia_id", nullable = false)
    @Schema(description = "Residência onde o aparelho está. No cadastro e na atualização basta informar o id.")
    private Residencia residencia;
}
