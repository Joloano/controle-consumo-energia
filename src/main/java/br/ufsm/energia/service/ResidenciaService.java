package br.ufsm.energia.service;

import br.ufsm.energia.dto.ResidenciaRequest;
import br.ufsm.energia.dto.ResidenciaResponse;
import br.ufsm.energia.exception.RecursoNaoEncontradoException;
import br.ufsm.energia.exception.RegraNegocioException;
import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.repository.AparelhoRepository;
import br.ufsm.energia.repository.ResidenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResidenciaService {

    private final ResidenciaRepository repository;
    private final AparelhoRepository aparelhoRepository;
    private final TarifaService tarifaService;

    @Transactional
    public ResidenciaResponse cadastrar(ResidenciaRequest dados) {
        Residencia residencia = new Residencia();
        copiarDados(dados, residencia);
        return new ResidenciaResponse(repository.save(residencia));
    }

    @Transactional(readOnly = true)
    public List<ResidenciaResponse> listar() {
        return repository.findAll(Sort.by("id")).stream()
                .map(ResidenciaResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResidenciaResponse buscarPorId(Long id) {
        return new ResidenciaResponse(buscarOuFalhar(id));
    }

    @Transactional
    public ResidenciaResponse atualizar(Long id, ResidenciaRequest dados) {
        Residencia residencia = buscarOuFalhar(id);
        copiarDados(dados, residencia);
        return new ResidenciaResponse(repository.save(residencia));
    }

    @Transactional
    public void excluir(Long id) {
        Residencia residencia = buscarOuFalhar(id);
        if (aparelhoRepository.existsByResidenciaId(residencia.getId())) {
            throw new RegraNegocioException("Residências com aparelhos cadastrados não podem ser excluídas");
        }
        repository.delete(residencia);
    }

    /** Usado pelas outras services para carregar a entidade; lança 404 se não existir. */
    Residencia buscarOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Residência não encontrada"));
    }

    private void copiarDados(ResidenciaRequest dados, Residencia residencia) {
        residencia.setNome(dados.nome());
        residencia.setEndereco(dados.endereco());
        residencia.setCidade(dados.cidade());
        residencia.setUf(dados.uf());
        residencia.setNumeroMoradores(dados.numeroMoradores());
        // A tarifa chega só pelo id: busca no banco (404 se não existir)
        residencia.setTarifa(tarifaService.buscarOuFalhar(dados.tarifaId()));
    }
}
