package br.ufsm.energia.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "tarifa")
@Getter
@Setter
@Schema(description = "Tarifa de energia com a bandeira tarifária vigente")
public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador da tarifa (gerado automaticamente)", example = "1")
    private Long id;

    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 3, max = 80, message = "O nome deve ter entre 3 e 80 caracteres")
    @Column(nullable = false, unique = true, length = 80)
    @Schema(description = "Nome único da tarifa", example = "RGE Sul - Residencial B1", minLength = 3, maxLength = 80)
    private String nome;

    @NotNull(message = "O valor do kWh é obrigatório")
    @Positive(message = "O valor do kWh deve ser maior que 0")
    @Digits(integer = 5, fraction = 5, message = "O valor do kWh deve ter no máximo 5 casas decimais")
    @Column(name = "valor_kwh", nullable = false, precision = 10, scale = 5)
    @Schema(description = "Valor do kWh em reais, sem o adicional de bandeira", example = "0.85")
    private BigDecimal valorKwh;

    @NotNull(message = "A bandeira é obrigatória")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Schema(description = "Bandeira tarifária vigente", example = "AMARELA")
    private BandeiraTarifaria bandeira;

    @NotNull(message = "O adicional da bandeira é obrigatório")
    @PositiveOrZero(message = "O adicional da bandeira deve ser maior ou igual a 0")
    @Digits(integer = 5, fraction = 5, message = "O adicional da bandeira deve ter no máximo 5 casas decimais")
    @Column(name = "adicional_bandeira", nullable = false, precision = 10, scale = 5)
    @Schema(description = "Adicional em reais por kWh cobrado pela bandeira (0 para bandeira VERDE)", example = "0.01885")
    private BigDecimal adicionalBandeira;
}
