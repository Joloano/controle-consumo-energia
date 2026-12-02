package br.ufsm.energia.controller;

import br.ufsm.energia.model.BandeiraTarifaria;
import br.ufsm.energia.model.Tarifa;
import br.ufsm.energia.repository.TarifaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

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
class TarifaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TarifaRepository repository;

    @Test
    void cadastraTarifaValida() throws Exception {
        mockMvc.perform(post("/tarifas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Tarifa Teste", "valorKwh": 0.85, "bandeira": "AMARELA", "adicionalBandeira": 0.01885}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/tarifas/[0-9]+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Tarifa Teste"))
                .andExpect(jsonPath("$.bandeira").value("AMARELA"));
    }

    @Test
    void rejeitaCamposInvalidosComMensagensPorCampo() throws Exception {
        mockMvc.perform(post("/tarifas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "", "valorKwh": 0, "bandeira": "VERDE", "adicionalBandeira": -1}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Dados inválidos"))
                .andExpect(jsonPath("$.campos.nome").exists())
                .andExpect(jsonPath("$.campos.valorKwh").exists())
                .andExpect(jsonPath("$.campos.adicionalBandeira").exists());
    }

    @Test
    void rejeitaBandeiraInexistente() throws Exception {
        mockMvc.perform(post("/tarifas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Tarifa Teste", "valorKwh": 0.85, "bandeira": "ROXA", "adicionalBandeira": 0}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejeitaNomeDuplicado() throws Exception {
        salvar("Tarifa Repetida", BandeiraTarifaria.VERDE, "0");

        mockMvc.perform(post("/tarifas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "tarifa repetida", "valorKwh": 0.9, "bandeira": "VERDE", "adicionalBandeira": 0}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Já existe uma tarifa com esse nome"));
    }

    @Test
    void rejeitaBandeiraVerdeComAdicional() throws Exception {
        mockMvc.perform(post("/tarifas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Tarifa Teste", "valorKwh": 0.85, "bandeira": "VERDE", "adicionalBandeira": 0.02}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("A bandeira VERDE não possui adicional"));
    }

    @Test
    void rejeitaBandeiraVermelhaSemAdicional() throws Exception {
        mockMvc.perform(post("/tarifas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Tarifa Teste", "valorKwh": 0.85, "bandeira": "VERMELHA_PATAMAR_1", "adicionalBandeira": 0}
                        """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscaPorIdEDevolve404QuandoNaoExiste() throws Exception {
        Tarifa tarifa = salvar("Tarifa Busca", BandeiraTarifaria.VERDE, "0");

        mockMvc.perform(get("/tarifas/{id}", tarifa.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Tarifa Busca"));

        mockMvc.perform(get("/tarifas/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Tarifa não encontrada"));
    }

    @Test
    void atualizaBandeiraVigente() throws Exception {
        Tarifa tarifa = salvar("Tarifa Atualizar", BandeiraTarifaria.VERDE, "0");

        mockMvc.perform(put("/tarifas/{id}", tarifa.getId()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"nome": "Tarifa Atualizar", "valorKwh": 0.85, "bandeira": "VERMELHA_PATAMAR_2", "adicionalBandeira": 0.07877}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(tarifa.getId()))
                .andExpect(jsonPath("$.bandeira").value("VERMELHA_PATAMAR_2"));
    }

    @Test
    void excluiTarifa() throws Exception {
        Tarifa tarifa = salvar("Tarifa Excluir", BandeiraTarifaria.VERDE, "0");

        mockMvc.perform(delete("/tarifas/{id}", tarifa.getId()))
                .andExpect(status().isNoContent());

        assertThat(repository.existsById(tarifa.getId())).isFalse();
    }

    private Tarifa salvar(String nome, BandeiraTarifaria bandeira, String adicional) {
        Tarifa tarifa = new Tarifa();
        tarifa.setNome(nome);
        tarifa.setValorKwh(new BigDecimal("0.85"));
        tarifa.setBandeira(bandeira);
        tarifa.setAdicionalBandeira(new BigDecimal(adicional));
        return repository.save(tarifa);
    }
}
