package br.ufsm.energia.support;

import br.ufsm.energia.model.BandeiraTarifaria;
import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.model.Tarifa;
import br.ufsm.energia.repository.ResidenciaRepository;
import br.ufsm.energia.repository.TarifaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Cria registros direto no banco para preparar o cenário dos testes.
 */
@Component
public class DadosDeTeste {

    @Autowired
    private TarifaRepository tarifaRepository;

    @Autowired
    private ResidenciaRepository residenciaRepository;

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
}
