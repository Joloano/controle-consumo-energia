package br.ufsm.energia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Registro das horas em que um aparelho ficou ligado em um dia.
 * As validações de entrada ficam no {@code UsoRequest}.
 */
@Entity
@Table(name = "uso")
@Getter
@Setter
public class Uso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aparelho_id", nullable = false)
    private Aparelho aparelho;

    @Column(name = "data_uso", nullable = false)
    private LocalDate data;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal horas;

    @Column(length = 200)
    private String observacao;
}
