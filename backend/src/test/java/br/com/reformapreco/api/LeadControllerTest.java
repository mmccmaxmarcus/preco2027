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
class LeadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("lead valido e criado com CNPJ normalizado")
    void leadValido() throws Exception {
        String corpo = """
                {
                  "nome": "Maria Silva",
                  "email": "Maria@Empresa.com.br",
                  "cnpj": "11.222.333/0001-81",
                  "empresa": "Empresa Exemplo"
                }
                """;

        mockMvc.perform(post("/api/leads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());
    }

    @Test
    @DisplayName("CNPJ invalido devolve 400")
    void cnpjInvalido() throws Exception {
        String corpo = """
                {
                  "nome": "Maria Silva",
                  "email": "maria@empresa.com.br",
                  "cnpj": "11.222.333/0001-80"
                }
                """;

        mockMvc.perform(post("/api/leads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("CNPJ invalido."));
    }

    @Test
    @DisplayName("email invalido devolve 400")
    void emailInvalido() throws Exception {
        String corpo = """
                {
                  "nome": "Maria Silva",
                  "email": "nao-e-email",
                  "cnpj": "11.222.333/0001-81"
                }
                """;

        mockMvc.perform(post("/api/leads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isBadRequest());
    }
}
