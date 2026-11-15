package br.ufsm.energia.repository;

import br.ufsm.energia.model.Aparelho;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AparelhoRepository extends JpaRepository<Aparelho, Long> {

    List<Aparelho> findByResidenciaIdOrderById(Long residenciaId);

    boolean existsByResidenciaId(Long residenciaId);

    boolean existsByResidenciaIdAndNomeIgnoreCaseAndIdNot(Long residenciaId, String nome, Long id);
}
