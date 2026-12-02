package br.ufsm.energia.service;

import br.ufsm.energia.dto.UsoRequest;
import br.ufsm.energia.dto.UsoResponse;
import br.ufsm.energia.exception.RecursoNaoEncontradoException;
import br.ufsm.energia.exception.RegraNegocioException;
import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.model.Uso;
import br.ufsm.energia.repository.UsoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsoService {

    private static final BigDecimal HORAS_DO_DIA = new BigDecimal("24");

    private final UsoRepository repository;
    private final AparelhoService aparelhoService;

    @Transactional
    public UsoResponse cadastrar(UsoRequest dados) {
        Uso uso = new Uso();
        copiarDados(dados, uso);
        return new UsoResponse(repository.save(uso));
    }

    /** Sem filtro devolve todos; com aparelhoId devolve só os usos do aparelho. Mais recentes primeiro. */
    @Transactional(readOnly = true)
    public List<UsoResponse> listar(Long aparelhoId) {
        List<Uso> usos;
        if (aparelhoId == null) {
            usos = repository.findAll(Sort.by(Sort.Order.desc("data"), Sort.Order.desc("id")));
        } else {
            aparelhoService.buscarOuFalhar(aparelhoId);
            usos = repository.findByAparelhoIdOrderByDataDescIdDesc(aparelhoId);
        }
        return usos.stream().map(UsoResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public UsoResponse buscarPorId(Long id) {
        return new UsoResponse(buscarOuFalhar(id));
    }

    @Transactional
    public UsoResponse atualizar(Long id, UsoRequest dados) {
        Uso uso = buscarOuFalhar(id);
        copiarDados(dados, uso);
        return new UsoResponse(repository.save(uso));
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarOuFalhar(id));
    }

    private Uso buscarOuFalhar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Uso não encontrado"));
    }

    private void copiarDados(UsoRequest dados, Uso uso) {
        // O aparelho chega só pelo id: busca no banco (404 se não existir)
        Aparelho aparelho = aparelhoService.buscarOuFalhar(dados.aparelhoId());

        // Na atualização o próprio registro não entra na soma do dia
        Long idAtual = uso.getId() == null ? -1L : uso.getId();
        BigDecimal horasJaRegistradas = repository.somarHorasDoDia(aparelho.getId(), dados.data(), idAtual);
        if (horasJaRegistradas.add(dados.horas()).compareTo(HORAS_DO_DIA) > 0) {
            throw new RegraNegocioException("A soma das horas de uso do aparelho nesse dia não pode passar de 24");
        }
        uso.setAparelho(aparelho);
        uso.setData(dados.data());
        uso.setHoras(dados.horas());
        uso.setObservacao(dados.observacao());
    }
}
