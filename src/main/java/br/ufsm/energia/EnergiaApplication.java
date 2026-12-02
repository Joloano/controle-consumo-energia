package br.ufsm.energia;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(info = @Info(
        title = "API de Controle de Consumo de Energia",
        version = "1.0",
        description = "Cadastro de residências, aparelhos, usos e tarifas, com estimativa da conta de luz "
                + "a partir da potência, das horas de uso e da bandeira tarifária. "
                + "Faça o login em POST /login e clique em Authorize para enviar o token."
), security = @SecurityRequirement(name = "bearer-key"))
// Botão Authorize do Swagger: envia o header Authorization: Bearer <token>
@SecurityScheme(name = "bearer-key", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
@SpringBootApplication
public class EnergiaApplication {

    public static void main(String[] args) {
        SpringApplication.run(EnergiaApplication.class, args);
    }
}
