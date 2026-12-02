package br.ufsm.energia.dto;

import br.ufsm.energia.model.Perfil;
import br.ufsm.energia.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

/** Nunca devolve a senha. */
@Schema(description = "Usuário devolvido pela API")
public record UsuarioResponse(

        @Schema(description = "Identificador do usuário", example = "3")
        Long id,

        @Schema(description = "Nome do usuário", example = "Maria Souza")
        String nome,

        @Schema(description = "Login", example = "maria")
        String login,

        @Schema(description = "Perfil de acesso", example = "USUARIO")
        Perfil perfil
) {
    public UsuarioResponse(Usuario usuario) {
        this(usuario.getId(), usuario.getNome(), usuario.getLogin(), usuario.getPerfil());
    }
}
