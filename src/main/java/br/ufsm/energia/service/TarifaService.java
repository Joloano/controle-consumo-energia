package br.ufsm.energia.service;

import br.ufsm.energia.dto.TarifaRequest;
import br.ufsm.energia.dto.TarifaResponse;
import br.ufsm.energia.exception.RecursoNaoEncontradoException;
import br.ufsm.energia.exception.RegraNegocioException;
import br.ufsm.energia.model.BandeiraTarifaria;
import br.ufsm.energia.model.Tarifa;
import br.ufsm.energia.repository.ResidenciaRepository;
import br.ufsm.energia.repository.TarifaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TarifaService {

    private final TarifaRepository repository;
    private final ResidenciaRepository residenciaRepository;

    @Transactional
    public TarifaResponse cadastrar(TarifaRequest dados) {
        Tarifa tarifa = new Tarifa();
        copiarDados(dados, tarifa);
        return new TarifaResponse(repository.save(tarifa));
    }

    @Transactional(readOnly = true)
    public List<TarifaResponse> listar() {
        return repository.findAll(Sort.by("id")).stream()
                .map(TarifaResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public TarifaResponse buscarPorId(Long id) {
        return new TarifaResponse(buscarOuFalhar(id));
    }

    @Transactional
    public TarifaResponse atualizar(Long id, TarifaRequest dados) {
        Tarifa tarifa = buscarOuFalhar(id);
        copiarDados(dados, tarifa);
        return new TarifaResponse(repository.save(tarifa));
    }

    @Transactional
    public void excluir(Long id) {
        Tarifa tarifa = buscarOuFalhar(id);
        if (residenciaRepository.existsByTarifaId(tarifa.getId())) {
            throw new RegraNegocioException("Tarifas vinculadas a residências não podem ser excluídas");
        }
        repository.delete(tarifa);
    }

    /** Usado pelas outras services para carregar a entidade; lança 404 se não existir. */
    Tarifa buscarOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tarifa não encontrada"));
    }

    private void copiarDados(TarifaRequest dados, Tarifa tarifa) {
        Long idAtual = tarifa.getId() == null ? -1L : tarifa.getId();
        if (repository.existsByNomeIgnoreCaseAndIdNot(dados.nome(), idAtual)) {
            throw new RegraNegocioException("Já existe uma tarifa com esse nome");
        }
        validarAdicionalDaBandeira(dados);
        tarifa.setNome(dados.nome());
        tarifa.setValorKwh(dados.valorKwh());
        tarifa.setBandeira(dados.bandeira());
        tarifa.setAdicionalBandeira(dados.adicionalBandeira());
    }

    private void validarAdicionalDaBandeira(TarifaRequest dados) {
        boolean temAdicional = dados.adicionalBandeira().signum() > 0;
        if (dados.bandeira() == BandeiraTarifaria.VERDE && temAdicional) {
            throw new RegraNegocioException("A bandeira VERDE não possui adicional");
        }
        if (dados.bandeira() != BandeiraTarifaria.VERDE && !temAdicional) {
            throw new RegraNegocioException("As bandeiras AMARELA e VERMELHA exigem adicional maior que 0");
        }
    }
}
