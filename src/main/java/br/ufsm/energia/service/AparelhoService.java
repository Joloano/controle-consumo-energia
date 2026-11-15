package br.ufsm.energia.service;

import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.repository.AparelhoRepository;
import br.ufsm.energia.repository.UsoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AparelhoService {

    private final AparelhoRepository repository;
    private final UsoRepository usoRepository;
    private final ResidenciaService residenciaService;

    @Transactional
    public Aparelho cadastrar(Aparelho aparelho) {
        aparelho.setId(null);
        return salvar(aparelho);
    }

    @Transactional(readOnly = true)
    public List<Aparelho> buscarTodos(Long residenciaId) {
        if (residenciaId == null) {
            return repository.findAll(Sort.by("id"));
        }
        residenciaService.buscarPorId(residenciaId);
        return repository.findByResidenciaIdOrderById(residenciaId);
    }

    @Transactional(readOnly = true)
    public Aparelho buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aparelho não encontrado"));
    }

    @Transactional
    public Aparelho atualizar(Long id, Aparelho aparelho) {
        Aparelho aparelhoAtual = buscarPorId(id);
        aparelho.setId(aparelhoAtual.getId());
        return salvar(aparelho);
    }

    @Transactional
    public void excluir(Long id) {
        Aparelho aparelho = buscarPorId(id);
        if (usoRepository.existsByAparelhoId(aparelho.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Aparelhos com usos registrados não podem ser excluídos");
        }
        repository.delete(aparelho);
    }

    private Aparelho salvar(Aparelho aparelho) {
        Long residenciaId = aparelho.getResidencia().getId();
        if (residenciaId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o id da residência");
        }
        Residencia residencia = residenciaService.buscarPorId(residenciaId);

        Long idAtual = aparelho.getId() == null ? -1L : aparelho.getId();
        if (repository.existsByResidenciaIdAndNomeIgnoreCaseAndIdNot(residenciaId, aparelho.getNome(), idAtual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Já existe um aparelho com esse nome nessa residência");
        }
        aparelho.setResidencia(residencia);
        return repository.save(aparelho);
    }
}
