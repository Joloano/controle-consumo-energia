package br.ufsm.energia.controller;

import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.model.Uso;
import br.ufsm.energia.repository.UsoRepository;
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

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
class UsoControllerTest {

    private static final String DIA = "2025-03-10";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DadosDeTeste dados;

    @Autowired
    private UsoRepository repository;

    private Aparelho aparelho;

    @BeforeEach
    void criaAparelho() {
        Residencia residencia = dados.residencia("Casa dos Usos", dados.tarifaVerde("Tarifa Usos"));
        aparelho = dados.aparelho("Ar-condicionado", 1400, residencia);
    }

    @Test
    void registraUso() throws Exception {
        mockMvc.perform(post("/usos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(aparelho.getId(), DIA, "6.5")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.data").value(DIA))
                .andExpect(jsonPath("$.horas").value(6.5))
                .andExpect(jsonPath("$.aparelhoNome").value("Ar-condicionado"));
    }

    @Test
    void rejeitaCamposInvalidos() throws Exception {
        mockMvc.perform(post("/usos").contentType(MediaType.APPLICATION_JSON).content("""
                        {"data": null, "horas": 25}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.aparelhoId").exists())
                .andExpect(jsonPath("$.campos.data").exists())
                .andExpect(jsonPath("$.campos.horas").value("As horas de uso não podem passar de 24 por dia"));
    }

    @Test
    void rejeitaDataFutura() throws Exception {
        String amanha = LocalDate.now().plusDays(1).toString();

        mockMvc.perform(post("/usos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(aparelho.getId(), amanha, "2")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.data").value("A data do uso não pode ser futura"));
    }

    @Test
    void rejeitaDataEmFormatoInvalido() throws Exception {
        mockMvc.perform(post("/usos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(aparelho.getId(), "10/03/2025", "2")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("JSON inválido ou com valor em formato incorreto"));
    }

    @Test
    void devolve404QuandoAparelhoNaoExiste() throws Exception {
        mockMvc.perform(post("/usos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(999999L, DIA, "2")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Aparelho não encontrado"));
    }

    @Test
    void rejeitaMaisDe24HorasNoMesmoDia() throws Exception {
        dados.uso(aparelho, DIA, "20");

        mockMvc.perform(post("/usos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(aparelho.getId(), DIA, "4.5")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem")
                        .value("A soma das horas de uso do aparelho nesse dia não pode passar de 24"));

        mockMvc.perform(post("/usos").contentType(MediaType.APPLICATION_JSON)
                        .content(json(aparelho.getId(), DIA, "4")))
                .andExpect(status().isCreated());
    }

    @Test
    void atualizacaoNaoContaOProprioRegistroNoLimiteDoDia() throws Exception {
        Uso uso = dados.uso(aparelho, DIA, "20");

        mockMvc.perform(put("/usos/{id}", uso.getId()).contentType(MediaType.APPLICATION_JSON)
                        .content(json(aparelho.getId(), DIA, "24")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(uso.getId()))
                .andExpect(jsonPath("$.horas").value(24));
    }

    @Test
    void filtraUsosPorAparelhoDoMaisRecenteParaOMaisAntigo() throws Exception {
        dados.uso(aparelho, "2025-03-10", "2");
        dados.uso(aparelho, "2025-03-12", "3");
        Aparelho outro = dados.aparelho("Geladeira", 150, aparelho.getResidencia());
        dados.uso(outro, "2025-03-11", "24");

        mockMvc.perform(get("/usos").param("aparelhoId", aparelho.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].data").value("2025-03-12"))
                .andExpect(jsonPath("$[1].data").value("2025-03-10"));
    }

    @Test
    void buscaPorIdEExclui() throws Exception {
        Uso uso = dados.uso(aparelho, DIA, "2");

        mockMvc.perform(get("/usos/{id}", uso.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.horas").value(2));

        mockMvc.perform(delete("/usos/{id}", uso.getId()))
                .andExpect(status().isNoContent());
        assertThat(repository.existsById(uso.getId())).isFalse();

        mockMvc.perform(get("/usos/{id}", uso.getId()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Uso não encontrado"));
    }

    @Test
    void naoExcluiAparelhoComUsos() throws Exception {
        dados.uso(aparelho, DIA, "2");

        mockMvc.perform(delete("/aparelhos/{id}", aparelho.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Aparelhos com usos registrados não podem ser excluídos"));
    }

    private String json(Long aparelhoId, String data, String horas) {
        return """
                {"aparelhoId": %d, "data": "%s", "horas": %s}
                """.formatted(aparelhoId, data, horas);
    }
}
