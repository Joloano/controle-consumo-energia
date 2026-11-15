package br.ufsm.energia.controller;

import br.ufsm.energia.model.Tarifa;
import br.ufsm.energia.service.TarifaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tarifas")
@RequiredArgsConstructor
@Tag(name = "Tarifas", description = "CRUD de tarifas e bandeiras tarifárias")
public class TarifaController {

    private final TarifaService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar tarifa",
            description = "A bandeira VERDE não aceita adicional; as demais exigem adicional maior que 0.")
    public Tarifa cadastrar(@RequestBody @Valid Tarifa tarifa) {
        return service.cadastrar(tarifa);
    }

    @GetMapping
    @Operation(summary = "Buscar todas as tarifas")
    public List<Tarifa> buscarTodas() {
        return service.buscarTodas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tarifa por id")
    public Tarifa buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar tarifa", description = "Use para trocar a bandeira vigente e o valor do kWh.")
    public Tarifa atualizar(@PathVariable Long id, @RequestBody @Valid Tarifa tarifa) {
        return service.atualizar(id, tarifa);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir tarifa", description = "Tarifas vinculadas a residências não podem ser excluídas.")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
