package br.ufsm.energia.controller;

import br.ufsm.energia.dto.AparelhoRequest;
import br.ufsm.energia.dto.AparelhoResponse;
import br.ufsm.energia.infra.ErroResposta;
import br.ufsm.energia.service.AparelhoService;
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
@RequestMapping("/aparelhos")
@RequiredArgsConstructor
@Tag(name = "Aparelhos", description = "CRUD de aparelhos das residências")
public class AparelhoController {

    private final AparelhoService service;

    @PostMapping
    @Operation(summary = "Cadastrar aparelho",
            description = "A residência é informada pelo id. O nome não pode se repetir na mesma residência.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Aparelho cadastrado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou nome repetido na residência",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Residência não encontrada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<AparelhoResponse> cadastrar(@RequestBody @Valid AparelhoRequest dados,
                                                      UriComponentsBuilder uriBuilder) {
        AparelhoResponse aparelho = service.cadastrar(dados);
        URI uri = uriBuilder.path("/aparelhos/{id}").buildAndExpand(aparelho.id()).toUri();
        return ResponseEntity.created(uri).body(aparelho);
    }

    @GetMapping
    @Operation(summary = "Listar aparelhos", description = "Sem filtro devolve todos; com residenciaId devolve só os da residência.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de aparelhos"),
            @ApiResponse(responseCode = "404", description = "Residência do filtro não encontrada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<List<AparelhoResponse>> listar(
            @Parameter(description = "Id da residência (opcional)", example = "1")
            @RequestParam(required = false) Long residenciaId) {
        return ResponseEntity.ok(service.listar(residenciaId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar aparelho por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aparelho encontrado"),
            @ApiResponse(responseCode = "404", description = "Aparelho não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<AparelhoResponse> buscarPorId(
            @Parameter(description = "Id do aparelho", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar aparelho")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aparelho atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou nome repetido na residência",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Aparelho ou residência não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<AparelhoResponse> atualizar(
            @Parameter(description = "Id do aparelho", example = "1") @PathVariable Long id,
            @RequestBody @Valid AparelhoRequest dados) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir aparelho", description = "Aparelhos com usos registrados não podem ser excluídos.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Aparelho excluído"),
            @ApiResponse(responseCode = "400", description = "Aparelho possui usos registrados",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Aparelho não encontrado",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Id do aparelho", example = "1") @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
