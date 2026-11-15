package br.ufsm.energia.support;

import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.model.BandeiraTarifaria;
import br.ufsm.energia.model.CategoriaAparelho;
import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.model.Tarifa;
import br.ufsm.energia.model.Uso;
import br.ufsm.energia.repository.AparelhoRepository;
import br.ufsm.energia.repository.ResidenciaRepository;
import br.ufsm.energia.repository.TarifaRepository;
import br.ufsm.energia.repository.UsoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Cria registros direto no banco para preparar o cenário dos testes.
 */
@Component
public class DadosDeTeste {

    @Autowired
    private TarifaRepository tarifaRepository;

    @Autowired
    private ResidenciaRepository residenciaRepository;

    @Autowired
    private AparelhoRepository aparelhoRepository;

    @Autowired
    private UsoRepository usoRepository;

    public Tarifa tarifa(String nome, String valorKwh, BandeiraTarifaria bandeira, String adicional) {
        Tarifa tarifa = new Tarifa();
        tarifa.setNome(nome);
        tarifa.setValorKwh(new BigDecimal(valorKwh));
        tarifa.setBandeira(bandeira);
        tarifa.setAdicionalBandeira(new BigDecimal(adicional));
        return tarifaRepository.save(tarifa);
    }

    public Tarifa tarifaVerde(String nome) {
        return tarifa(nome, "0.85", BandeiraTarifaria.VERDE, "0");
    }

    public Residencia residencia(String nome, Tarifa tarifa) {
        Residencia residencia = new Residencia();
        residencia.setNome(nome);
        residencia.setEndereco("Rua de Teste, 100");
        residencia.setCidade("Santa Maria");
        residencia.setUf("RS");
        residencia.setNumeroMoradores(3);
        residencia.setTarifa(tarifa);
        return residenciaRepository.save(residencia);
    }

    public Aparelho aparelho(String nome, int potenciaWatts, Residencia residencia) {
        Aparelho aparelho = new Aparelho();
        aparelho.setNome(nome);
        aparelho.setPotenciaWatts(potenciaWatts);
        aparelho.setCategoria(CategoriaAparelho.OUTROS);
        aparelho.setResidencia(residencia);
        return aparelhoRepository.save(aparelho);
    }

    public Uso uso(Aparelho aparelho, String data, String horas) {
        Uso uso = new Uso();
        uso.setAparelho(aparelho);
        uso.setData(LocalDate.parse(data));
        uso.setHoras(new BigDecimal(horas));
        return usoRepository.save(uso);
    }
}
