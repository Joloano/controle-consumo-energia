package br.ufsm.energia.service;

import br.ufsm.energia.dto.AparelhoRequest;
import br.ufsm.energia.dto.AparelhoResponse;
import br.ufsm.energia.exception.RecursoNaoEncontradoException;
import br.ufsm.energia.exception.RegraNegocioException;
import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.repository.AparelhoRepository;
import br.ufsm.energia.repository.UsoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AparelhoService {

    private final AparelhoRepository repository;
    private final UsoRepository usoRepository;
    private final ResidenciaService residenciaService;

    @Transactional
    public AparelhoResponse cadastrar(AparelhoRequest dados) {
        Aparelho aparelho = new Aparelho();
        copiarDados(dados, aparelho);
        return new AparelhoResponse(repository.save(aparelho));
    }

    /** Sem filtro devolve todos; com residenciaId devolve só os aparelhos da residência. */
    @Transactional(readOnly = true)
    public List<AparelhoResponse> listar(Long residenciaId) {
        List<Aparelho> aparelhos;
        if (residenciaId == null) {
            aparelhos = repository.findAll(Sort.by("id"));
        } else {
            residenciaService.buscarOuFalhar(residenciaId);
            aparelhos = repository.findByResidenciaIdOrderById(residenciaId);
        }
        return aparelhos.stream().map(AparelhoResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public AparelhoResponse buscarPorId(Long id) {
        return new AparelhoResponse(buscarOuFalhar(id));
    }

    @Transactional
    public AparelhoResponse atualizar(Long id, AparelhoRequest dados) {
        Aparelho aparelho = buscarOuFalhar(id);
        copiarDados(dados, aparelho);
        return new AparelhoResponse(repository.save(aparelho));
    }

    @Transactional
    public void excluir(Long id) {
        Aparelho aparelho = buscarOuFalhar(id);
        if (usoRepository.existsByAparelhoId(aparelho.getId())) {
            throw new RegraNegocioException("Aparelhos com usos registrados não podem ser excluídos");
        }
        repository.delete(aparelho);
    }

    /** Usado pelas outras services para carregar a entidade; lança 404 se não existir. */
    Aparelho buscarOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aparelho não encontrado"));
    }

    private void copiarDados(AparelhoRequest dados, Aparelho aparelho) {
        // A residência chega só pelo id: busca no banco (404 se não existir)
        var residencia = residenciaService.buscarOuFalhar(dados.residenciaId());

        Long idAtual = aparelho.getId() == null ? -1L : aparelho.getId();
        if (repository.existsByResidenciaIdAndNomeIgnoreCaseAndIdNot(residencia.getId(), dados.nome(), idAtual)) {
            throw new RegraNegocioException("Já existe um aparelho com esse nome nessa residência");
        }
        aparelho.setNome(dados.nome());
        aparelho.setPotenciaWatts(dados.potenciaWatts());
        aparelho.setCategoria(dados.categoria());
        aparelho.setResidencia(residencia);
    }
}
