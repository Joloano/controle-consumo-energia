package br.ufsm.energia.controller;

import br.ufsm.energia.dto.LoginRequest;
import br.ufsm.energia.dto.TokenResponse;
import br.ufsm.energia.infra.ErroResposta;
import br.ufsm.energia.infra.security.TokenServiceJWT;
import br.ufsm.energia.model.Usuario;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoint de login customizado: confere login e senha e devolve o token JWT.
 */
@RestController
@RequestMapping("/login")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Login e geração do token JWT")
@SecurityRequirements // rota pública: não exige token no Swagger
public class AutenticacaoController {

    private final AuthenticationManager authenticationManager;
    private final TokenServiceJWT tokenService;

    @PostMapping
    @Operation(summary = "Fazer login", description = "Usuários iniciais: admin/admin123 (ADMIN) e usuario/user123 (USUARIO).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login feito, token gerado"),
            @ApiResponse(responseCode = "400", description = "Login ou senha não informados",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class))),
            @ApiResponse(responseCode = "401", description = "Login ou senha inválidos",
                    content = @Content(schema = @Schema(implementation = ErroResposta.class)))
    })
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest dados) {
        var credenciais = new UsernamePasswordAuthenticationToken(dados.login(), dados.senha());
        // O AuthenticationManager usa o AutenticacaoService (busca no banco) e o BCrypt para conferir a senha
        Authentication autenticacao = authenticationManager.authenticate(credenciais);
        String token = tokenService.gerarToken((Usuario) autenticacao.getPrincipal());
        return ResponseEntity.ok(new TokenResponse(token));
    }
}
