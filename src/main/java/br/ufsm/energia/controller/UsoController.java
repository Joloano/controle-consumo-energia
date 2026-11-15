package br.ufsm.energia.controller;

import br.ufsm.energia.model.Uso;
import br.ufsm.energia.service.UsoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/usos")
@RequiredArgsConstructor
@Tag(name = "Usos", description = "Registro das horas de uso dos aparelhos")
public class UsoController {

    private static final String EXEMPLO = """
            {
              "aparelho": { "id": 1 },
              "data": "2026-11-10",
              "horas": 1.5,
              "observacao": "Banhos da família"
            }""";

    private final UsoService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar uso",
            description = "A data não pode ser futura e a soma das horas do aparelho no dia não pode passar de 24.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = Uso.class), examples = @ExampleObject(EXEMPLO)))
    public Uso cadastrar(@RequestBody @Valid Uso uso) {
        return service.cadastrar(uso);
    }

    @GetMapping
    @Operation(summary = "Buscar usos", description = "Sem filtro devolve todos; com aparelhoId devolve só os do aparelho. Mais recentes primeiro.")
    public List<Uso> buscarTodos(
            @Parameter(description = "Id do aparelho (opcional)", example = "1")
            @RequestParam(required = false) Long aparelhoId) {
        return service.buscarTodos(aparelhoId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar uso por id")
    public Uso buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar uso")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = Uso.class), examples = @ExampleObject(EXEMPLO)))
    public Uso atualizar(@PathVariable Long id, @RequestBody @Valid Uso uso) {
        return service.atualizar(id, uso);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir uso")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
