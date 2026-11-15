package br.ufsm.energia.controller;

import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.service.AparelhoService;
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
@RequestMapping("/aparelhos")
@RequiredArgsConstructor
@Tag(name = "Aparelhos", description = "CRUD de aparelhos das residências")
public class AparelhoController {

    private static final String EXEMPLO = """
            {
              "nome": "Chuveiro elétrico",
              "potenciaWatts": 5500,
              "categoria": "HIGIENE",
              "residencia": { "id": 1 }
            }""";

    private final AparelhoService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar aparelho",
            description = "A residência é informada apenas pelo id. O nome não pode se repetir na mesma residência.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = Aparelho.class), examples = @ExampleObject(EXEMPLO)))
    public Aparelho cadastrar(@RequestBody @Valid Aparelho aparelho) {
        return service.cadastrar(aparelho);
    }

    @GetMapping
    @Operation(summary = "Buscar aparelhos", description = "Sem filtro devolve todos; com residenciaId devolve só os da residência.")
    public List<Aparelho> buscarTodos(
            @Parameter(description = "Id da residência (opcional)", example = "1")
            @RequestParam(required = false) Long residenciaId) {
        return service.buscarTodos(residenciaId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar aparelho por id")
    public Aparelho buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar aparelho")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = Aparelho.class), examples = @ExampleObject(EXEMPLO)))
    public Aparelho atualizar(@PathVariable Long id, @RequestBody @Valid Aparelho aparelho) {
        return service.atualizar(id, aparelho);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir aparelho", description = "Aparelhos com usos registrados não podem ser excluídos.")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }
}
