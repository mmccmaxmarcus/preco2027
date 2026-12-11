package br.com.reformapreco.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SimulacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String CORPO_VALIDO = """
            {
              "regime": "SIMPLES_HIBRIDO",
              "versaoRegra": "2027",
              "margemDesejada": 0.20,
              "itens": [
                { "descricao": "Camiseta", "custo": 80.00, "precoAtual": 100.00 }
              ]
            }
            """;

    @Test
    @DisplayName("POST /api/simulacao devolve preco sugerido e credito")
    void simulacaoValida() throws Exception {
        mockMvc.perform(post("/api/simulacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(CORPO_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.regime").value("SIMPLES_HIBRIDO"))
                .andExpect(jsonPath("$.versaoRegra").value("2027"))
                .andExpect(jsonPath("$.aliquotaTotal").value(0.113))
                .andExpect(jsonPath("$.itens[0].precoSugerido").value(111.3))
                .andExpect(jsonPath("$.itens[0].creditoComprador").value(11.3))
                .andExpect(jsonPath("$.itens[0].variacaoPercentual").value(0.113));
    }

    @Test
    @DisplayName("aliquota personalizada tem prioridade sobre a tabela")
    void aliquotaPersonalizada() throws Exception {
        String corpo = """
                {
                  "regime": "LUCRO_REAL",
                  "aliquotaPersonalizada": 0.20,
                  "margemDesejada": 0.20,
                  "itens": [
                    { "descricao": "Produto", "custo": 80.00, "precoAtual": 100.00 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/simulacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.versaoRegra").value("personalizada"))
                .andExpect(jsonPath("$.aliquotaTotal").value(0.20));
    }

    @Test
    @DisplayName("regime invalido devolve 400 com mensagem")
    void regimeInvalido() throws Exception {
        String corpo = CORPO_VALIDO.replace("SIMPLES_HIBRIDO", "REGIME_QUE_NAO_EXISTE");

        mockMvc.perform(post("/api/simulacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    @DisplayName("lista sem itens devolve 400")
    void listaVazia() throws Exception {
        String corpo = """
                {
                  "regime": "SIMPLES",
                  "versaoRegra": "2027",
                  "margemDesejada": 0.20,
                  "itens": []
                }
                """;

        mockMvc.perform(post("/api/simulacao")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/regras expoe a tabela versionada")
    void listarRegras() throws Exception {
        mockMvc.perform(get("/api/regras"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].versao").value("2026"))
                .andExpect(jsonPath("$[1].versao").value("2027"));
    }
}
