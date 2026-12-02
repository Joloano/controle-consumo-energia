package br.ufsm.energia.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Residência cujo consumo de energia é controlado.
 * As validações de entrada ficam no {@code ResidenciaRequest}.
 */
@Entity
@Table(name = "residencia")
@Getter
@Setter
public class Residencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nome;

    @Column(nullable = false, length = 150)
    private String endereco;

    @Column(nullable = false, length = 80)
    private String cidade;

    @Column(nullable = false, length = 2)
    private String uf;

    @Column(name = "numero_moradores")
    private Integer numeroMoradores;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tarifa_id", nullable = false)
    private Tarifa tarifa;
}
