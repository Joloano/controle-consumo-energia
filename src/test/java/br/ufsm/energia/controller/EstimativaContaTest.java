package br.ufsm.energia.controller;

import br.ufsm.energia.model.Aparelho;
import br.ufsm.energia.model.BandeiraTarifaria;
import br.ufsm.energia.model.Residencia;
import br.ufsm.energia.model.Tarifa;
import br.ufsm.energia.repository.ResidenciaRepository;
import br.ufsm.energia.support.DadosDeTeste;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@WithMockUser(roles = "ADMIN")
class EstimativaContaTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DadosDeTeste dados;

    @Autowired
    private ResidenciaRepository residenciaRepository;

    @Test
    void calculaEstimativaComPotenciaHorasEBandeira() throws Exception {
        Tarifa tarifa = dados.tarifa("Tarifa Amarela", "0.80", BandeiraTarifaria.AMARELA, "0.02");
        Residencia residencia = dados.residencia("Casa Estimativa", tarifa);
        Aparelho aquecedor = dados.aparelho("Aquecedor", 1500, residencia);
        Aparelho ventilador = dados.aparelho("Ventilador", 100, residencia);

        dados.uso(aquecedor, "2025-03-10", "2");   // 1500 W x 2 h  = 3 kWh
        dados.uso(aquecedor, "2025-03-20", "2");   // 1500 W x 2 h  = 3 kWh
        dados.uso(ventilador, "2025-03-15", "10"); //  100 W x 10 h = 1 kWh
        dados.uso(aquecedor, "2025-04-01", "5");   // outro mes: fica fora

        Residencia vizinha = dados.residencia("Casa Vizinha", tarifa);
        dados.uso(dados.aparelho("Forno", 2000, vizinha), "2025-03-10", "3"); // outra residencia: fica fora

        mockMvc.perform(get("/residencias/{id}/estimativa-conta", residencia.getId())
                        .param("mes", "3").param("ano", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.residenciaId").value(residencia.getId()))
                .andExpect(jsonPath("$.residencia").value("Casa Estimativa"))
                .andExpect(jsonPath("$.mes").value(3))
                .andExpect(jsonPath("$.ano").value(2025))
                .andExpect(jsonPath("$.tarifa").value("Tarifa Amarela"))
                .andExpect(jsonPath("$.bandeira").value("AMARELA"))
                .andExpect(jsonPath("$.consumoTotalKwh").value(7.0))
                .andExpect(jsonPath("$.valorEnergia").value(5.60))          // 7 kWh x 0,80
                .andExpect(jsonPath("$.valorAdicionalBandeira").value(0.14)) // 7 kWh x 0,02
                .andExpect(jsonPath("$.valorTotal").value(5.74))
                .andExpect(jsonPath("$.itens", hasSize(2)))
                .andExpect(jsonPath("$.itens[0].aparelho").value("Aquecedor"))
                .andExpect(jsonPath("$.itens[0].potenciaWatts").value(1500))
                .andExpect(jsonPath("$.itens[0].horasUso").value(4.0))
                .andExpect(jsonPath("$.itens[0].consumoKwh").value(6.0))
                .andExpect(jsonPath("$.itens[0].custoEstimado").value(4.92)) // 6 kWh x 0,82
                .andExpect(jsonPath("$.itens[1].aparelho").value("Ventilador"))
                .andExpect(jsonPath("$.itens[1].consumoKwh").value(1.0))
                .andExpect(jsonPath("$.itens[1].custoEstimado").value(0.82));
    }

    @Test
    void bandeiraVerdeNaoGeraAdicional() throws Exception {
        Residencia residencia = dados.residencia("Casa Verde", dados.tarifaVerde("Tarifa Verde")); // 0,85 por kWh
        dados.uso(dados.aparelho("Chuveiro", 5500, residencia), "2025-03-10", "0.5");              // 2,75 kWh

        mockMvc.perform(get("/residencias/{id}/estimativa-conta", residencia.getId())
                        .param("mes", "3").param("ano", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bandeira").value("VERDE"))
                .andExpect(jsonPath("$.consumoTotalKwh").value(2.75))
                .andExpect(jsonPath("$.valorEnergia").value(2.34)) // 2,75 x 0,85 = 2,3375
                .andExpect(jsonPath("$.valorAdicionalBandeira").value(0.0))
                .andExpect(jsonPath("$.valorTotal").value(2.34));
    }

    @Test
    void mesSemUsoDevolveContaZerada() throws Exception {
        Residencia residencia = dados.residencia("Casa Vazia", dados.tarifaVerde("Tarifa Vazia"));

        mockMvc.perform(get("/residencias/{id}/estimativa-conta", residencia.getId())
                        .param("mes", "1").param("ano", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consumoTotalKwh").value(0.0))
                .andExpect(jsonPath("$.valorTotal").value(0.0))
                .andExpect(jsonPath("$.itens", hasSize(0)));
    }

    @Test
    void semParametrosUsaOMesAtual() throws Exception {
        Residencia residencia = dados.residencia("Casa Atual", dados.tarifaVerde("Tarifa Atual"));
        LocalDate hoje = LocalDate.now();
        dados.uso(dados.aparelho("Geladeira", 150, residencia), hoje.toString(), "24"); // 3,6 kWh

        mockMvc.perform(get("/residencias/{id}/estimativa-conta", residencia.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mes").value(hoje.getMonthValue()))
                .andExpect(jsonPath("$.ano").value(hoje.getYear()))
                .andExpect(jsonPath("$.consumoTotalKwh").value(3.6));
    }

    @Test
    void calculaEstimativaDaCargaInicial() throws Exception {
        Residencia casa = residenciaRepository.findAll().stream()
                .filter(residencia -> residencia.getNome().equals("Casa da Familia Silva"))
                .findFirst().orElseThrow();

        // Novembro/2026: chuveiro 11 kWh + geladeira 10,8 kWh + ar-condicionado 19,6 kWh + TV 0,6 kWh
        mockMvc.perform(get("/residencias/{id}/estimativa-conta", casa.getId())
                        .param("mes", "11").param("ano", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bandeira").value("AMARELA"))
                .andExpect(jsonPath("$.consumoTotalKwh").value(42.0))
                .andExpect(jsonPath("$.valorEnergia").value(35.70))         // 42 x 0,85
                .andExpect(jsonPath("$.valorAdicionalBandeira").value(0.79)) // 42 x 0,01885 = 0,7917
                .andExpect(jsonPath("$.valorTotal").value(36.49))
                .andExpect(jsonPath("$.itens", hasSize(4)))
                .andExpect(jsonPath("$.itens[0].aparelho").value("Ar-condicionado 12000 BTU"));
    }

    @Test
    void devolve404QuandoResidenciaNaoExiste() throws Exception {
        mockMvc.perform(get("/residencias/{id}/estimativa-conta", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Residência não encontrada"));
    }

    @Test
    void rejeitaMesEAnoInvalidos() throws Exception {
        Residencia residencia = dados.residencia("Casa Periodo", dados.tarifaVerde("Tarifa Periodo"));

        mockMvc.perform(get("/residencias/{id}/estimativa-conta", residencia.getId()).param("mes", "13"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("O mês deve estar entre 1 e 12"));

        mockMvc.perform(get("/residencias/{id}/estimativa-conta", residencia.getId()).param("ano", "1800"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("O ano deve estar entre 2000 e 2100"));

        mockMvc.perform(get("/residencias/{id}/estimativa-conta", residencia.getId()).param("mes", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Valor inválido para o parâmetro 'mes'"));
    }
}
