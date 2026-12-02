package br.ufsm.energia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Tarifa de energia com a bandeira tarifária vigente.
 * As validações de entrada ficam no {@code TarifaRequest}.
 */
@Entity
@Table(name = "tarifa")
@Getter
@Setter
public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nome;

    @Column(name = "valor_kwh", nullable = false, precision = 10, scale = 5)
    private BigDecimal valorKwh;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BandeiraTarifaria bandeira;

    @Column(name = "adicional_bandeira", nullable = false, precision = 10, scale = 5)
    private BigDecimal adicionalBandeira;
}
