package br.ufsm.energia.controller;

import br.ufsm.energia.dto.TarifaRequest;
import br.ufsm.energia.dto.TarifaResponse;
import br.ufsm.energia.infra.ErroResposta;
import br.ufsm.energia.service.TarifaService;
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
@RequestMapping("/tarifas")
@RequiredArgsConstructor
@Tag(name = "Tarifas", description = "CRUD de tarifas e bandeiras tarifárias")
public class TarifaController {

    private final TarifaService service;

    @PostMapping
    @Operation(summary = "Cadastrar tarifa",
            description = "A bandeira VERDE não aceita adicional; as demais exigem adicional maior que 0.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Tarifa cadastrada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos, nome repetido ou adicional incompatível com a bandeira",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<TarifaResponse> cadastrar(@RequestBody @Valid TarifaRequest dados,
                                                    UriComponentsBuilder uriBuilder) {
        TarifaResponse tarifa = service.cadastrar(dados);
        // created(uri) coloca no header Location o endereço do recurso criado
        URI uri = uriBuilder.path("/tarifas/{id}").buildAndExpand(tarifa.id()).toUri();
        return ResponseEntity.created(uri).body(tarifa);
    }

    @GetMapping
    @Operation(summary = "Listar todas as tarifas")
    @ApiResponse(responseCode = "200", description = "Lista de tarifas")
    public ResponseEntity<List<TarifaResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tarifa por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarifa encontrada"),
            @ApiResponse(responseCode = "404", description = "Tarifa não encontrada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<TarifaResponse> buscarPorId(
            @Parameter(description = "Id da tarifa", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar tarifa", description = "Use para trocar a bandeira vigente e o valor do kWh.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tarifa atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou regra de negócio violada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Tarifa não encontrada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<TarifaResponse> atualizar(
            @Parameter(description = "Id da tarifa", example = "1") @PathVariable Long id,
            @RequestBody @Valid TarifaRequest dados) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir tarifa", description = "Tarifas vinculadas a residências não podem ser excluídas.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Tarifa excluída"),
            @ApiResponse(responseCode = "400", description = "Tarifa vinculada a residências",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Tarifa não encontrada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Id da tarifa", example = "1") @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
