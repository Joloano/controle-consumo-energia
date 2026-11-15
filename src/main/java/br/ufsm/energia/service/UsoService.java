package br.ufsm.energia.service;

import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.model.Uso;
import br.ufsm.energia.repository.UsoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsoService {

    private static final BigDecimal HORAS_DO_DIA = new BigDecimal("24");

    private final UsoRepository repository;
    private final AparelhoService aparelhoService;

    @Transactional
    public Uso cadastrar(Uso uso) {
        uso.setId(null);
        return salvar(uso);
    }

    @Transactional(readOnly = true)
    public List<Uso> buscarTodos(Long aparelhoId) {
        if (aparelhoId == null) {
            return repository.findAll(Sort.by(Sort.Order.desc("data"), Sort.Order.desc("id")));
        }
        aparelhoService.buscarPorId(aparelhoId);
        return repository.findByAparelhoIdOrderByDataDescIdDesc(aparelhoId);
    }

    @Transactional(readOnly = true)
    public Uso buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Uso não encontrado"));
    }

    @Transactional
    public Uso atualizar(Long id, Uso uso) {
        Uso usoAtual = buscarPorId(id);
        uso.setId(usoAtual.getId());
        return salvar(uso);
    }

    @Transactional
    public void excluir(Long id) {
        Uso uso = buscarPorId(id);
        repository.delete(uso);
    }

    private Uso salvar(Uso uso) {
        Long aparelhoId = uso.getAparelho().getId();
        if (aparelhoId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o id do aparelho");
        }
        Aparelho aparelho = aparelhoService.buscarPorId(aparelhoId);

        Long idAtual = uso.getId() == null ? -1L : uso.getId();
        BigDecimal horasJaRegistradas = repository.somarHorasDoDia(aparelhoId, uso.getData(), idAtual);
        if (horasJaRegistradas.add(uso.getHoras()).compareTo(HORAS_DO_DIA) > 0) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "A soma das horas de uso do aparelho nesse dia não pode passar de 24");
        }
        uso.setAparelho(aparelho);
        return repository.save(uso);
    }
}
