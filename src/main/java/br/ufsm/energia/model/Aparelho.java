package br.ufsm.energia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Aparelho elétrico de uma residência.
 * As validações de entrada ficam no {@code AparelhoRequest}.
 */
@Entity
@Table(name = "aparelho")
@Getter
@Setter
public class Aparelho {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nome;

    @Column(name = "potencia_watts", nullable = false)
    private Integer potenciaWatts;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CategoriaAparelho categoria;

    @ManyToOne(optional = false)
    @JoinColumn(name = "residencia_id", nullable = false)
    private Residencia residencia;
}
