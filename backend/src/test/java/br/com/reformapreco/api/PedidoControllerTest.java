package br.com.reformapreco.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("pedido e criado com o valor configurado")
    void pedidoCriado() throws Exception {
        String corpo = """
                {
                  "email": "maria@empresa.com.br",
                  "cnpj": "11.222.333/0001-81"
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.valor").value(197.0))
                .andExpect(jsonPath("$.mensagem").exists());
    }

    @Test
    @DisplayName("pedido com CNPJ invalido devolve 400")
    void pedidoCnpjInvalido() throws Exception {
        String corpo = """
                {
                  "email": "maria@empresa.com.br",
                  "cnpj": "00000000000000"
                }
                """;

        mockMvc.perform(post("/api/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("status de pedido inexistente devolve 404")
    void statusInexistente() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .get("/api/pedidos/999999"))
                .andExpect(status().isNotFound());
    }
}
