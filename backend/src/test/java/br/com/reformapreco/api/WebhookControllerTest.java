package br.com.reformapreco.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.pagamento.asaas.webhook-token=segredo")
@AutoConfigureMockMvc
class WebhookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PedidoRepository pedidos;

    @Test
    @DisplayName("CHECKOUT_PAID marca o pedido como pago")
    void checkoutPago() throws Exception {
        Pedido pedido = pedidos.save(new Pedido("maria@empresa.com.br", "11222333000181", new BigDecimal("197.00")));
        pedido.registrarCheckout("chk_1", "https://asaas.com/checkoutSession/show?id=chk_1");
        pedidos.save(pedido);

        String corpo = """
                {
                  "event": "CHECKOUT_PAID",
                  "checkout": { "id": "chk_1", "status": "PAID" }
                }
                """;

        mockMvc.perform(post("/api/webhooks/asaas")
                        .header("asaas-access-token", "segredo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isOk());

        assertThat(pedidos.findById(pedido.getId()).orElseThrow().getStatus())
                .isEqualTo(Pedido.Status.PAGO);
    }

    @Test
    @DisplayName("CHECKOUT_EXPIRED cancela o pedido")
    void checkoutExpirado() throws Exception {
        Pedido pedido = pedidos.save(new Pedido("joao@empresa.com.br", "11222333000181", new BigDecimal("197.00")));
        pedido.registrarCheckout("chk_2", null);
        pedidos.save(pedido);

        String corpo = """
                {
                  "event": "CHECKOUT_EXPIRED",
                  "checkout": { "id": "chk_2", "status": "EXPIRED" }
                }
                """;

        mockMvc.perform(post("/api/webhooks/asaas")
                        .header("asaas-access-token", "segredo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isOk());

        assertThat(pedidos.findById(pedido.getId()).orElseThrow().getStatus())
                .isEqualTo(Pedido.Status.CANCELADO);
    }

    @Test
    @DisplayName("token invalido devolve 401 e nao altera o pedido")
    void tokenInvalido() throws Exception {
        Pedido pedido = pedidos.save(new Pedido("ana@empresa.com.br", "11222333000181", new BigDecimal("197.00")));
        pedido.registrarCheckout("chk_3", null);
        pedidos.save(pedido);

        String corpo = """
                {
                  "event": "CHECKOUT_PAID",
                  "checkout": { "id": "chk_3", "status": "PAID" }
                }
                """;

        mockMvc.perform(post("/api/webhooks/asaas")
                        .header("asaas-access-token", "errado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isUnauthorized());

        assertThat(pedidos.findById(pedido.getId()).orElseThrow().getStatus())
                .isEqualTo(Pedido.Status.PENDENTE);
    }

    @Test
    @DisplayName("evento desconhecido responde 200 sem efeito")
    void eventoDesconhecido() throws Exception {
        String corpo = """
                {
                  "event": "CHECKOUT_CREATED",
                  "checkout": { "id": "chk_inexistente" }
                }
                """;

        mockMvc.perform(post("/api/webhooks/asaas")
                        .header("asaas-access-token", "segredo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(corpo))
                .andExpect(status().isOk());
    }
}
