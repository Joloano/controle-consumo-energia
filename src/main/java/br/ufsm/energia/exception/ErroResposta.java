package br.ufsm.energia.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Map;

@Schema(description = "Corpo padrão das respostas de erro")
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResposta(

        @Schema(description = "Momento em que o erro ocorreu", example = "2026-11-15T10:30:00")
        LocalDateTime timestamp,

        @Schema(description = "Código de status HTTP", example = "400")
        int status,

        @Schema(description = "Nome do status HTTP", example = "Bad Request")
        String erro,

        @Schema(description = "Descrição do problema", example = "Dados inválidos")
        String mensagem,

        @Schema(description = "Caminho da requisição", example = "/aparelhos")
        String caminho,

        @Schema(description = "Mensagens de validação por campo (apenas em erros de validação)",
                example = "{\"potenciaWatts\": \"A potência deve ser maior que 0\"}")
        Map<String, String> campos
) {
}
