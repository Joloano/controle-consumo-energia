package br.ufsm.energia.infra.security;

import br.ufsm.energia.model.Usuario;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Gera e valida o token JWT (biblioteca java-jwt da Auth0).
 */
@Service
public class TokenServiceJWT {

    private static final String EMISSOR = "API Controle de Consumo de Energia";

    /** Segredo usado na assinatura; vem do application.properties (variável JWT_SECRET). */
    @Value("${api.security.token.secret}")
    private String segredo;

    @Value("${api.security.token.expiracao-horas:2}")
    private long horasDeValidade;

    public String gerarToken(Usuario usuario) {
        return JWT.create()
                .withIssuer(EMISSOR)
                .withSubject(usuario.getLogin())
                .withClaim("perfil", usuario.getPerfil().name())
                .withExpiresAt(Instant.now().plus(horasDeValidade, ChronoUnit.HOURS))
                .sign(Algorithm.HMAC256(segredo));
    }

    /** Devolve o login guardado no token, ou null se o token for inválido ou estiver expirado. */
    public String getSubject(String token) {
        try {
            return JWT.require(Algorithm.HMAC256(segredo))
                    .withIssuer(EMISSOR)
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException e) {
            return null;
        }
    }
}
