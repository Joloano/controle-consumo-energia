package br.ufsm.energia.controller;

import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.repository.AparelhoRepository;
import br.ufsm.energia.support.DadosDeTeste;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
class AparelhoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DadosDeTeste dados;

    @Autowired
    private AparelhoRepository repository;

    private Residencia residencia;

    @BeforeEach
    void criaResidencia() {
        residencia = dados.residencia("Casa dos Aparelhos", dados.tarifaVerde("Tarifa Aparelhos"));
    }

    @Test
    void cadastraAparelho() throws Exception {
        mockMvc.perform(post("/aparelhos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Chuveiro elétrico", 5500, residencia.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Chuveiro elétrico"))
                .andExpect(jsonPath("$.potenciaWatts").value(5500))
                .andExpect(jsonPath("$.categoria").value("HIGIENE"))
                .andExpect(jsonPath("$.residenciaNome").value("Casa dos Aparelhos"));
    }

    @Test
    void rejeitaCamposInvalidos() throws Exception {
        mockMvc.perform(post("/aparelhos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "", "potenciaWatts": 0}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.potenciaWatts").value("A potência deve ser maior que 0"))
                .andExpect(jsonPath("$.campos.categoria").exists())
                .andExpect(jsonPath("$.campos.residenciaId").exists());
    }

    @Test
    void devolve404QuandoResidenciaNaoExiste() throws Exception {
        mockMvc.perform(post("/aparelhos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Geladeira", 150, 999999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Residência não encontrada"));
    }

    @Test
    void rejeitaNomeRepetidoNaMesmaResidencia() throws Exception {
        dados.aparelho("Geladeira", 150, residencia);

        mockMvc.perform(post("/aparelhos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("geladeira", 200, residencia.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Já existe um aparelho com esse nome nessa residência"));
    }

    @Test
    void aceitaMesmoNomeEmResidenciasDiferentes() throws Exception {
        dados.aparelho("Geladeira", 150, residencia);
        Residencia outra = dados.residencia("Outra Casa", residencia.getTarifa());

        mockMvc.perform(post("/aparelhos").contentType(MediaType.APPLICATION_JSON)
                        .content(json("Geladeira", 150, outra.getId())))
                .andExpect(status().isCreated());
    }

    @Test
    void filtraAparelhosPorResidencia() throws Exception {
        dados.aparelho("Geladeira", 150, residencia);
        dados.aparelho("Televisão", 120, residencia);
        Residencia outra = dados.residencia("Outra Casa", residencia.getTarifa());
        dados.aparelho("Micro-ondas", 1200, outra);

        mockMvc.perform(get("/aparelhos").param("residenciaId", residencia.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nome").value("Geladeira"))
                .andExpect(jsonPath("$[1].nome").value("Televisão"));

        mockMvc.perform(get("/aparelhos").param("residenciaId", "999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void atualizaAparelhoMantendoOProprioNome() throws Exception {
        Aparelho aparelho = dados.aparelho("Geladeira", 150, residencia);

        mockMvc.perform(put("/aparelhos/{id}", aparelho.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content(json("Geladeira", 180, residencia.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(aparelho.getId()))
                .andExpect(jsonPath("$.potenciaWatts").value(180));
    }

    @Test
    void excluiAparelhoEDevolve404QuandoNaoExiste() throws Exception {
        Aparelho aparelho = dados.aparelho("Geladeira", 150, residencia);

        mockMvc.perform(delete("/aparelhos/{id}", aparelho.getId()))
                .andExpect(status().isNoContent());
        assertThat(repository.existsById(aparelho.getId())).isFalse();

        mockMvc.perform(delete("/aparelhos/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Aparelho não encontrado"));
    }

    @Test
    void naoExcluiResidenciaComAparelhos() throws Exception {
        dados.aparelho("Geladeira", 150, residencia);

        mockMvc.perform(delete("/residencias/{id}", residencia.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Residências com aparelhos cadastrados não podem ser excluídas"));
    }

    private String json(String nome, int potencia, Long residenciaId) {
        return """
                {"nome": "%s", "potenciaWatts": %d, "categoria": "HIGIENE", "residenciaId": %d}
                """.formatted(nome, potencia, residenciaId);
    }
}
