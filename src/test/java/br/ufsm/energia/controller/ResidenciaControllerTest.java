package br.ufsm.energia.controller;

import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.model.Tarifa;
import br.ufsm.energia.repository.ResidenciaRepository;
import br.ufsm.energia.support.DadosDeTeste;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
class ResidenciaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DadosDeTeste dados;

    @Autowired
    private ResidenciaRepository repository;

    @Test
    void cadastraResidenciaEDevolveTarifaCompleta() throws Exception {
        Tarifa tarifa = dados.tarifaVerde("Tarifa Residencia");

        mockMvc.perform(post("/residencias").contentType(MediaType.APPLICATION_JSON).content(json(tarifa.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Casa de Teste"))
                .andExpect(jsonPath("$.tarifaId").value(tarifa.getId()))
                .andExpect(jsonPath("$.tarifaNome").value("Tarifa Residencia"))
                .andExpect(jsonPath("$.bandeira").value("VERDE"));
    }

    @Test
    void rejeitaCamposInvalidos() throws Exception {
        mockMvc.perform(post("/residencias").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "ab", "endereco": "", "cidade": "Santa Maria", "uf": "rs", "numeroMoradores": 0}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.endereco").exists())
                .andExpect(jsonPath("$.campos.uf").exists())
                .andExpect(jsonPath("$.campos.numeroMoradores").exists())
                .andExpect(jsonPath("$.campos.tarifaId").value("A tarifa é obrigatória"));
    }

    @Test
    void cadastroDevolveLocationDoRecursoCriado() throws Exception {
        Tarifa tarifa = dados.tarifaVerde("Tarifa Location");

        mockMvc.perform(post("/residencias").contentType(MediaType.APPLICATION_JSON).content(json(tarifa.getId())))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/residencias/[0-9]+")));
    }

    @Test
    void devolve404QuandoTarifaNaoExiste() throws Exception {
        mockMvc.perform(post("/residencias").contentType(MediaType.APPLICATION_JSON).content(json(999999L)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Tarifa não encontrada"));
    }

    @Test
    void buscaTodasEPorId() throws Exception {
        Residencia residencia = dados.residencia("Casa Busca", dados.tarifaVerde("Tarifa Busca"));

        mockMvc.perform(get("/residencias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == %d)].nome".formatted(residencia.getId())).value("Casa Busca"));

        mockMvc.perform(get("/residencias/{id}", residencia.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Casa Busca"));

        mockMvc.perform(get("/residencias/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Residência não encontrada"));
    }

    @Test
    void atualizaResidenciaTrocandoATarifa() throws Exception {
        Residencia residencia = dados.residencia("Casa Antiga", dados.tarifaVerde("Tarifa Antiga"));
        Tarifa novaTarifa = dados.tarifaVerde("Tarifa Nova");

        mockMvc.perform(put("/residencias/{id}", residencia.getId())
                        .contentType(MediaType.APPLICATION_JSON).content(json(novaTarifa.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(residencia.getId()))
                .andExpect(jsonPath("$.nome").value("Casa de Teste"))
                .andExpect(jsonPath("$.tarifaNome").value("Tarifa Nova"));
    }

    @Test
    void excluiResidencia() throws Exception {
        Residencia residencia = dados.residencia("Casa Excluir", dados.tarifaVerde("Tarifa Excluir"));

        mockMvc.perform(delete("/residencias/{id}", residencia.getId()))
                .andExpect(status().isNoContent());

        assertThat(repository.existsById(residencia.getId())).isFalse();
    }

    @Test
    void naoExcluiTarifaVinculadaAResidencia() throws Exception {
        Tarifa tarifa = dados.tarifaVerde("Tarifa Em Uso");
        dados.residencia("Casa Vinculada", tarifa);

        mockMvc.perform(delete("/tarifas/{id}", tarifa.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Tarifas vinculadas a residências não podem ser excluídas"));
    }

    private String json(Long tarifaId) {
        return """
                {
                  "nome": "Casa de Teste",
                  "endereco": "Rua das Acácias, 120",
                  "cidade": "Santa Maria",
                  "uf": "RS",
                  "numeroMoradores": 4,
                  "tarifaId": %d
                }""".formatted(tarifaId);
    }
}
