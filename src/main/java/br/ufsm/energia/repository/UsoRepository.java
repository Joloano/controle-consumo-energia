package br.ufsm.energia.repository;

import br.ufsm.energia.model.Uso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface UsoRepository extends JpaRepository<Uso, Long> {

    List<Uso> findByAparelhoIdOrderByDataDescIdDesc(Long aparelhoId);

    boolean existsByAparelhoId(Long aparelhoId);

    /** Usos de todos os aparelhos de uma residência dentro de um período (datas inclusivas). */
    List<Uso> findByAparelhoResidenciaIdAndDataBetween(Long residenciaId, LocalDate inicio, LocalDate fim);

    /**
     * Soma as horas já registradas para o aparelho no dia, desconsiderando o próprio registro
     * (necessário na atualização).
     */
    @Query("""
            select coalesce(sum(u.horas), 0)
            from Uso u
            where u.aparelho.id = :aparelhoId and u.data = :data and u.id <> :idIgnorado
            """)
    BigDecimal somarHorasDoDia(@Param("aparelhoId") Long aparelhoId,
                               @Param("data") LocalDate data,
                               @Param("idIgnorado") Long idIgnorado);
}
