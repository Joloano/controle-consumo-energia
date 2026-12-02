package br.ufsm.energia.dto;

import br.ufsm.energia.model.Perfil;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para cadastrar um usuário")
public record UsuarioRequest(

        @Schema(description = "Nome do usuário", example = "Maria Souza")
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 3, max = 80, message = "O nome deve ter entre 3 e 80 caracteres")
        String nome,

        @Schema(description = "Login único, usado para entrar na API", example = "maria")
        @NotBlank(message = "O login é obrigatório")
        @Pattern(regexp = "[a-zA-Z0-9._-]{3,50}",
                message = "O login deve ter de 3 a 50 caracteres entre letras, números, ponto, hífen e sublinhado")
        String login,

        @Schema(description = "Senha (guardada com BCrypt)", example = "senha123")
        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres")
        String senha,

        @Schema(description = "Perfil de acesso", example = "USUARIO")
        @NotNull(message = "O perfil é obrigatório")
        Perfil perfil
) {
}
