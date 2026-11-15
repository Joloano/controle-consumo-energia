package br.ufsm.energia.repository;

import br.ufsm.energia.model.Tarifa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TarifaRepository extends JpaRepository<Tarifa, Long> {

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
