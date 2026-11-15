package br.ufsm.energia.service;

import br.ufsm.energia.model.BandeiraTarifaria;
import br.ufsm.energia.model.Tarifa;
import br.ufsm.energia.repository.ResidenciaRepository;
import br.ufsm.energia.repository.TarifaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TarifaService {

    private final TarifaRepository repository;
    private final ResidenciaRepository residenciaRepository;

    @Transactional
    public Tarifa cadastrar(Tarifa tarifa) {
        tarifa.setId(null);
        return salvar(tarifa);
    }

    @Transactional(readOnly = true)
    public List<Tarifa> buscarTodas() {
        return repository.findAll(Sort.by("id"));
    }

    @Transactional(readOnly = true)
    public Tarifa buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tarifa não encontrada"));
    }

    @Transactional
    public Tarifa atualizar(Long id, Tarifa tarifa) {
        Tarifa tarifaAtual = buscarPorId(id);
        tarifa.setId(tarifaAtual.getId());
        return salvar(tarifa);
    }

    @Transactional
    public void excluir(Long id) {
        Tarifa tarifa = buscarPorId(id);
        if (residenciaRepository.existsByTarifaId(tarifa.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Tarifas vinculadas a residências não podem ser excluídas");
        }
        repository.delete(tarifa);
    }

    private Tarifa salvar(Tarifa tarifa) {
        Long idAtual = tarifa.getId() == null ? -1L : tarifa.getId();
        if (repository.existsByNomeIgnoreCaseAndIdNot(tarifa.getNome(), idAtual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma tarifa com esse nome");
        }
        validarAdicionalDaBandeira(tarifa);
        return repository.save(tarifa);
    }

    private void validarAdicionalDaBandeira(Tarifa tarifa) {
        boolean temAdicional = tarifa.getAdicionalBandeira().signum() > 0;
        if (tarifa.getBandeira() == BandeiraTarifaria.VERDE && temAdicional) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A bandeira VERDE não possui adicional");
        }
        if (tarifa.getBandeira() != BandeiraTarifaria.VERDE && !temAdicional) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "As bandeiras AMARELA e VERMELHA exigem adicional maior que 0");
        }
    }
}
