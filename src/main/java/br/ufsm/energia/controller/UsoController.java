package br.ufsm.energia.controller;

import br.ufsm.energia.dto.UsoRequest;
import br.ufsm.energia.dto.UsoResponse;
import br.ufsm.energia.infra.ErroResposta;
import br.ufsm.energia.service.UsoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/usos")
@RequiredArgsConstructor
@Tag(name = "Usos", description = "Registro das horas de uso dos aparelhos")
public class UsoController {

    private final UsoService service;

    @PostMapping
    @Operation(summary = "Registrar uso",
            description = "A data não pode ser futura e a soma das horas do aparelho no dia não pode passar de 24.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Uso registrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou mais de 24 horas no dia",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Aparelho não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<UsoResponse> cadastrar(@RequestBody @Valid UsoRequest dados,
                                                 UriComponentsBuilder uriBuilder) {
        UsoResponse uso = service.cadastrar(dados);
        URI uri = uriBuilder.path("/usos/{id}").buildAndExpand(uso.id()).toUri();
        return ResponseEntity.created(uri).body(uso);
    }

    @GetMapping
    @Operation(summary = "Listar usos", description = "Sem filtro devolve todos; com aparelhoId devolve só os do aparelho. Mais recentes primeiro.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de usos"),
            @ApiResponse(responseCode = "404", description = "Aparelho do filtro não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<List<UsoResponse>> listar(
            @Parameter(description = "Id do aparelho (opcional)", example = "1")
            @RequestParam(required = false) Long aparelhoId) {
        return ResponseEntity.ok(service.listar(aparelhoId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar uso por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Uso encontrado"),
            @ApiResponse(responseCode = "404", description = "Uso não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<UsoResponse> buscarPorId(
            @Parameter(description = "Id do uso", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar uso")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Uso atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou mais de 24 horas no dia",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Uso ou aparelho não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<UsoResponse> atualizar(
            @Parameter(description = "Id do uso", example = "1") @PathVariable Long id,
            @RequestBody @Valid UsoRequest dados) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir uso")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Uso excluído"),
            @ApiResponse(responseCode = "404", description = "Uso não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Id do uso", example = "1") @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
