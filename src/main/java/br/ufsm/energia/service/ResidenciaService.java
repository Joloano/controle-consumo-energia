package br.ufsm.energia.service;

import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.repository.AparelhoRepository;
import br.ufsm.energia.repository.ResidenciaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ResidenciaService {

    private final ResidenciaRepository repository;
    private final AparelhoRepository aparelhoRepository;
    private final TarifaService tarifaService;

    @Transactional
    public Residencia cadastrar(Residencia residencia) {
        residencia.setId(null);
        return salvar(residencia);
    }

    @Transactional(readOnly = true)
    public List<Residencia> buscarTodas() {
        return repository.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Residencia buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Residência não encontrada"));
    }

    @Transactional
    public Residencia atualizar(Long id, Residencia residencia) {
        Residencia residenciaAtual = buscarPorId(id);
        residencia.setId(residenciaAtual.getId());
        return salvar(residencia);
    }

    @Transactional
    public void excluir(Long id) {
        Residencia residencia = buscarPorId(id);
        if (aparelhoRepository.existsByResidenciaId(residencia.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Residências com aparelhos cadastrados não podem ser excluídas");
        }
        repository.delete(residencia);
    }

    private Residencia salvar(Residencia residencia) {
        Long tarifaId = residencia.getTarifa().getId();
        if (tarifaId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o id da tarifa");
        }
        // Troca o objeto que veio no JSON (so com o id) pela tarifa do banco; da 404 se nao existir.
        residencia.setTarifa(tarifaService.buscarPorId(tarifaId));
        return repository.save(residencia);
    }
}
