package br.ufsm.energia;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DocumentacaoOpenApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void publicaTodosOsEndpointsNoOpenApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("API de Controle de Consumo de Energia"))
                .andExpect(jsonPath("$.paths['/tarifas']").exists())
                .andExpect(jsonPath("$.paths['/residencias']").exists())
                .andExpect(jsonPath("$.paths['/aparelhos']").exists())
                .andExpect(jsonPath("$.paths['/usos']").exists())
                .andExpect(jsonPath("$.paths['/residencias/{id}/estimativa-conta'].get").exists())
                .andExpect(jsonPath("$.paths['/aparelhos'].post.responses['201']").exists())
                .andExpect(jsonPath("$.components.schemas.AparelhoRequest.properties.residenciaId.example").value(1))
                .andExpect(jsonPath("$.components.schemas.ErroResposta").exists());
    }
}
