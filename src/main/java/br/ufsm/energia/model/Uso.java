package br.ufsm.energia.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "uso")
@Getter
@Setter
@Schema(description = "Registro das horas em que um aparelho ficou ligado em um dia")
public class Uso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador do uso (gerado automaticamente)", example = "1")
    private Long id;

    @NotNull(message = "O aparelho é obrigatório")
    @ManyToOne(optional = false)
    @JoinColumn(name = "aparelho_id", nullable = false)
    @Schema(description = "Aparelho utilizado. No cadastro e na atualização basta informar o id.")
    private Aparelho aparelho;

    @NotNull(message = "A data é obrigatória")
    @PastOrPresent(message = "A data do uso não pode ser futura")
    @Column(name = "data_uso", nullable = false)
    @Schema(description = "Dia em que o aparelho foi usado", example = "2026-11-10")
    private LocalDate data;

    @NotNull(message = "As horas de uso são obrigatórias")
    @Positive(message = "As horas de uso devem ser maiores que 0")
    @DecimalMax(value = "24", message = "As horas de uso não podem passar de 24 por dia")
    @Digits(integer = 2, fraction = 2, message = "As horas de uso devem ter no máximo 2 casas decimais")
    @Column(nullable = false, precision = 4, scale = 2)
    @Schema(description = "Horas de uso no dia (1.5 = 1h30min)", example = "1.5", maximum = "24")
    private BigDecimal horas;

    @Size(max = 200, message = "A observação deve ter no máximo 200 caracteres")
    @Column(length = 200)
    @Schema(description = "Observação livre (opcional)", example = "Banhos da família", maxLength = 200)
    private String observacao;
}
