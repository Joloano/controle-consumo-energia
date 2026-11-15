package br.ufsm.energia.repository;

import br.ufsm.energia.model.Residencia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResidenciaRepository extends JpaRepository<Residencia, Long> {

    boolean existsByTarifaId(Long tarifaId);
}
