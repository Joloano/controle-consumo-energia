package br.ufsm.energia.service;

import br.ufsm.energia.dto.EstimativaConta;
import br.ufsm.energia.dto.ItemEstimativa;
import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.model.Tarifa;
import br.ufsm.energia.model.Uso;
import br.ufsm.energia.repository.UsoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula a estimativa da conta de energia de uma residência em um mês.
 *
 * <pre>
 * consumo (kWh)        = potência (W) × horas de uso ÷ 1000
 * valor da energia     = consumo total × valor do kWh
 * adicional da bandeira = consumo total × adicional da bandeira
 * total                = valor da energia + adicional da bandeira
 * </pre>
 */
@Service
@RequiredArgsConstructor
public class EstimativaContaService {

    private static final BigDecimal WATTS_POR_QUILOWATT = new BigDecimal("1000");
    private static final int CASAS_KWH = 3;
    private static final int CASAS_REAIS = 2;

    private final ResidenciaService residenciaService;
    private final UsoRepository usoRepository;

    @Transactional(readOnly = true)
    public EstimativaConta estimar(Long residenciaId, Integer mes, Integer ano) {
        Residencia residencia = residenciaService.buscarPorId(residenciaId);
        Tarifa tarifa = residencia.getTarifa();
        YearMonth periodo = resolverPeriodo(mes, ano);

        List<Uso> usos = usoRepository.findByAparelhoResidenciaIdAndDataBetween(
                residenciaId, periodo.atDay(1), periodo.atEndOfMonth());

        BigDecimal precoFinalKwh = tarifa.getValorKwh().add(tarifa.getAdicionalBandeira());
        List<ItemEstimativa> itens = agruparPorAparelho(usos).entrySet().stream()
                .map(entrada -> criarItem(entrada.getKey(), entrada.getValue(), precoFinalKwh))
                .sorted(Comparator.comparing(ItemEstimativa::consumoKwh).reversed()
                        .thenComparing(ItemEstimativa::aparelho))
                .toList();

        BigDecimal consumoTotal = usos.stream()
                .map(uso -> consumoKwh(uso.getAparelho(), uso.getHoras()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal valorEnergia = emReais(consumoTotal.multiply(tarifa.getValorKwh()));
        BigDecimal valorBandeira = emReais(consumoTotal.multiply(tarifa.getAdicionalBandeira()));

        return new EstimativaConta(
                residencia.getId(),
                residencia.getNome(),
                periodo.getMonthValue(),
                periodo.getYear(),
                tarifa.getNome(),
                tarifa.getBandeira(),
                tarifa.getValorKwh(),
                tarifa.getAdicionalBandeira(),
                emKwh(consumoTotal),
                valorEnergia,
                valorBandeira,
                valorEnergia.add(valorBandeira),
                itens);
    }

    /** Sem parâmetros usa o mês atual; informando só um deles, o outro vem da data atual. */
    private YearMonth resolverPeriodo(Integer mes, Integer ano) {
        YearMonth atual = YearMonth.now();
        int mesEscolhido = mes != null ? mes : atual.getMonthValue();
        int anoEscolhido = ano != null ? ano : atual.getYear();
        if (mesEscolhido < 1 || mesEscolhido > 12) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O mês deve estar entre 1 e 12");
        }
        if (anoEscolhido < 2000 || anoEscolhido > 2100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O ano deve estar entre 2000 e 2100");
        }
        return YearMonth.of(anoEscolhido, mesEscolhido);
    }

    private Map<Aparelho, BigDecimal> agruparPorAparelho(List<Uso> usos) {
        Map<Long, Aparelho> aparelhos = new LinkedHashMap<>();
        Map<Long, BigDecimal> horas = new LinkedHashMap<>();
        for (Uso uso : usos) {
            Long aparelhoId = uso.getAparelho().getId();
            aparelhos.putIfAbsent(aparelhoId, uso.getAparelho());
            horas.merge(aparelhoId, uso.getHoras(), BigDecimal::add);
        }
        Map<Aparelho, BigDecimal> horasPorAparelho = new LinkedHashMap<>();
        horas.forEach((aparelhoId, total) -> horasPorAparelho.put(aparelhos.get(aparelhoId), total));
        return horasPorAparelho;
    }

    private ItemEstimativa criarItem(Aparelho aparelho, BigDecimal horas, BigDecimal precoFinalKwh) {
        BigDecimal consumo = consumoKwh(aparelho, horas);
        return new ItemEstimativa(
                aparelho.getId(),
                aparelho.getNome(),
                aparelho.getPotenciaWatts(),
                horas,
                emKwh(consumo),
                emReais(consumo.multiply(precoFinalKwh)));
    }

    private BigDecimal consumoKwh(Aparelho aparelho, BigDecimal horas) {
        return BigDecimal.valueOf(aparelho.getPotenciaWatts()).multiply(horas).divide(WATTS_POR_QUILOWATT);
    }

    private BigDecimal emKwh(BigDecimal valor) {
        return valor.setScale(CASAS_KWH, RoundingMode.HALF_UP);
    }

    private BigDecimal emReais(BigDecimal valor) {
        return valor.setScale(CASAS_REAIS, RoundingMode.HALF_UP);
    }
}
