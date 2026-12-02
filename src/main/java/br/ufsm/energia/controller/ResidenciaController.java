package br.ufsm.energia.controller;

import br.ufsm.energia.dto.EstimativaConta;
import br.ufsm.energia.dto.ResidenciaRequest;
import br.ufsm.energia.dto.ResidenciaResponse;
import br.ufsm.energia.infra.ErroResposta;
import br.ufsm.energia.service.EstimativaContaService;
import br.ufsm.energia.service.ResidenciaService;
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
@RequestMapping("/residencias")
@RequiredArgsConstructor
@Tag(name = "Residências", description = "CRUD de residências e estimativa da conta de energia")
public class ResidenciaController {

    private final ResidenciaService service;
    private final EstimativaContaService estimativaContaService;

    @PostMapping
    @Operation(summary = "Cadastrar residência", description = "A tarifa é informada pelo id e precisa existir.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Residência cadastrada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Tarifa não encontrada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<ResidenciaResponse> cadastrar(@RequestBody @Valid ResidenciaRequest dados,
                                                        UriComponentsBuilder uriBuilder) {
        ResidenciaResponse residencia = service.cadastrar(dados);
        URI uri = uriBuilder.path("/residencias/{id}").buildAndExpand(residencia.id()).toUri();
        return ResponseEntity.created(uri).body(residencia);
    }

    @GetMapping
    @Operation(summary = "Listar todas as residências")
    @ApiResponse(responseCode = "200", description = "Lista de residências")
    public ResponseEntity<List<ResidenciaResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar residência por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Residência encontrada"),
            @ApiResponse(responseCode = "404", description = "Residência não encontrada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<ResidenciaResponse> buscarPorId(
            @Parameter(description = "Id da residência", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/{id}/estimativa-conta")
    @Operation(summary = "Estimar a conta de energia do mês",
            description = """
                    Soma os usos registrados no mês para os aparelhos da residência e calcula:

                    - consumo (kWh) = potência (W) × horas de uso ÷ 1000
                    - valor da energia = consumo total × valor do kWh da tarifa
                    - adicional da bandeira = consumo total × adicional da bandeira vigente
                    - total = valor da energia + adicional da bandeira

                    Sem `mes` e `ano` considera o mês atual.""")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estimativa calculada"),
            @ApiResponse(responseCode = "400", description = "Mês ou ano inválido",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Residência não encontrada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<EstimativaConta> estimarConta(
            @Parameter(description = "Id da residência", example = "1") @PathVariable Long id,
            @Parameter(description = "Mês de 1 a 12 (padrão: mês atual)", example = "11")
            @RequestParam(required = false) Integer mes,
            @Parameter(description = "Ano com 4 dígitos (padrão: ano atual)", example = "2026")
            @RequestParam(required = false) Integer ano) {
        return ResponseEntity.ok(estimativaContaService.estimar(id, mes, ano));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar residência")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Residência atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Residência ou tarifa não encontrada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<ResidenciaResponse> atualizar(
            @Parameter(description = "Id da residência", example = "1") @PathVariable Long id,
            @RequestBody @Valid ResidenciaRequest dados) {
        return ResponseEntity.ok(service.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir residência", description = "Residências com aparelhos cadastrados não podem ser excluídas.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Residência excluída"),
            @ApiResponse(responseCode = "400", description = "Residência possui aparelhos",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "404", description = "Residência não encontrada",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Id da residência", example = "1") @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
