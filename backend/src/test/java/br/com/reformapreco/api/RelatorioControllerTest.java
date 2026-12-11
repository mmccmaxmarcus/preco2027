package br.com.reformapreco.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RelatorioControllerTest {

    private static final String SIMULACAO = """
            {
              "regime": "SIMPLES_HIBRIDO",
              "versaoRegra": "2027",
              "margemDesejada": 0.20,
              "itens": [
                { "descricao": "Camiseta", "custo": 80.00, "precoAtual": 100.00 }
              ]
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PedidoRepository repository;

    private String pedidoComToken(int dias) {
        Pedido pedido = new Pedido("maria@exemplo.com.br", "11222333000181", new BigDecimal("197.00"));
        pedido.guardarSimulacao(SIMULACAO);
        String token = pedido.gerarToken(dias);
        repository.save(pedido);
        return token;
    }

    @Test
    @DisplayName("token valido devolve o PDF")
    void pdfComTokenValido() throws Exception {
        String token = pedidoComToken(7);

        mockMvc.perform(get("/api/relatorios/" + token))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=relatorio-preco-2027.pdf"));
    }

    @Test
    @DisplayName("token valido devolve o CSV")
    void csvComTokenValido() throws Exception {
        String token = pedidoComToken(7);

        mockMvc.perform(get("/api/relatorios/" + token + "/csv"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Camiseta")));
    }

    @Test
    @DisplayName("token inexistente devolve 404")
    void tokenInexistente() throws Exception {
        mockMvc.perform(get("/api/relatorios/token-que-nao-existe"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("token expirado devolve 404")
    void tokenExpirado() throws Exception {
        String token = pedidoComToken(-1);

        mockMvc.perform(get("/api/relatorios/" + token))
                .andExpect(status().isNotFound());
    }
}
