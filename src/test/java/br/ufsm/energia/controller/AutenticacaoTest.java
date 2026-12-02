package br.ufsm.energia.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Fluxo completo de segurança com token real: login, acesso com e sem token e perfis.
 * Usa os usuários criados pela migration V6 (admin/admin123 e usuario/user123).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AutenticacaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginValidoDevolveToken() throws Exception {
        mockMvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\": \"admin\", \"senha\": \"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(not(blankOrNullString())))
                .andExpect(jsonPath("$.tipo").value("Bearer"));
    }

    @Test
    void loginComSenhaErradaDevolve401() throws Exception {
        mockMvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\": \"admin\", \"senha\": \"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").value("Login ou senha inválidos"));

        mockMvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\": \"nao-existe\", \"senha\": \"qualquer\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginSemCamposDevolve400() throws Exception {
        mockMvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.login").exists())
                .andExpect(jsonPath("$.campos.senha").exists());
    }

    @Test
    void semTokenDevolve401() throws Exception {
        mockMvc.perform(get("/residencias"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoDevolve401() throws Exception {
        mockMvc.perform(get("/residencias").header("Authorization", "Bearer token-falso"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void comTokenAcessaAsRotas() throws Exception {
        String token = login("usuario", "user123");

        mockMvc.perform(get("/residencias").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/tarifas").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void usuarioComumNaoAlteraTarifasNemUsuarios() throws Exception {
        String token = login("usuario", "user123");

        mockMvc.perform(post("/tarifas").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"nome": "Tarifa X", "valorKwh": 0.8, "bandeira": "VERDE", "adicionalBandeira": 0}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/usuarios").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCadastraUsuarioQueConsegueLogar() throws Exception {
        String token = login("admin", "admin123");

        mockMvc.perform(post("/usuarios").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"nome": "Maria Souza", "login": "maria", "senha": "senha123", "perfil": "USUARIO"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.login").value("maria"))
                .andExpect(jsonPath("$.perfil").value("USUARIO"))
                .andExpect(jsonPath("$.senha").doesNotExist());

        login("maria", "senha123");

        mockMvc.perform(post("/usuarios").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"nome": "Outra Maria", "login": "MARIA", "senha": "senha123", "perfil": "USUARIO"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Já existe um usuário com esse login"));
    }

    @Test
    void swaggerEPublico() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes['bearer-key'].scheme").value("bearer"));
    }

    private String login(String login, String senha) throws Exception {
        String resposta = mockMvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\": \"%s\", \"senha\": \"%s\"}".formatted(login, senha)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }
}
