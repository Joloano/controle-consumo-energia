package br.ufsm.energia.controller;

import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.service.ResidenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/residencias")
@RequiredArgsConstructor
@Tag(name = "Residências", description = "CRUD de residências e estimativa da conta de energia")
public class ResidenciaController {

    private static final String EXEMPLO = """
            {
              "nome": "Casa da Família Silva",
              "endereco": "Rua das Acácias, 120",
              "cidade": "Santa Maria",
              "uf": "RS",
              "numeroMoradores": 4,
              "tarifa": { "id": 1 }
            }""";

    private final ResidenciaService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar residência", description = "A tarifa é informada apenas pelo id e precisa existir.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = Residencia.class), examples = @ExampleObject(EXEMPLO)))
    public Residencia cadastrar(@RequestBody @Valid Residencia residencia) {
        return service.cadastrar(residencia);
    }

    @GetMapping
    @Operation(summary = "Buscar todas as residências")
    public List<Residencia> buscarTodas() {
        return service.buscarTodas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar residência por id")
    public Residencia buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar residência")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = Residencia.class), examples = @ExampleObject(EXEMPLO)))
    public Residencia atualizar(@PathVariable Long id, @RequestBody @Valid Residencia residencia) {
        return service.atualizar(id, residencia);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir residência", description = "Residências com aparelhos cadastrados não podem ser excluídas.")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
