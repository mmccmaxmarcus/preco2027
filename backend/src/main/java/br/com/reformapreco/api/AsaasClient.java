package br.com.reformapreco.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Cliente do Asaas Checkout (POST /v3/checkouts).
 *
 * <p>Autenticacao pelo header {@code access_token} (API Key). A confirmacao do pagamento
 * NAO vem do redirecionamento: vem do webhook {@code CHECKOUT_PAID}.</p>
 */
@Component
public class AsaasClient {

    private static final Logger log = LoggerFactory.getLogger(AsaasClient.class);
    private static final String BASE_PADRAO = "https://api.asaas.com/v3";

    private final AsaasProperties props;
    private final RestClient http;

    public AsaasClient(AsaasProperties props) {
        this.props = props;
        String base = props.baseUrl() == null || props.baseUrl().isBlank() ? BASE_PADRAO : props.baseUrl();
        this.http = RestClient.builder().baseUrl(base).build();
    }

    public boolean configurado() {
        return props.configurado();
    }

    public record CheckoutCriado(String id, String link) {
    }

    private record RespostaCheckout(String id, String link) {
    }

    public CheckoutCriado criarCheckout(Pedido pedido, String frontendUrl) {
        if (!configurado()) {
            return null;
        }
        if (frontendUrl == null || !frontendUrl.startsWith("https://")) {
            // O Asaas exige URLs de callback https. Sem isso, nao criamos o checkout
            // e o pedido segue para o fallback manual.
            log.warn("FRONTEND_URL precisa ser https para criar checkout no Asaas. Pedido {} em fallback.",
                    pedido.getId());
            return null;
        }

        String retorno = frontendUrl + "/pedido/" + pedido.getId();
        Map<String, Object> corpo = Map.of(
                "billingTypes", List.of("PIX", "CREDIT_CARD"),
                "chargeTypes", List.of("DETACHED"),
                "minutesToExpire", 1440,
                "callback", Map.of(
                        "successUrl", retorno,
                        "cancelUrl", retorno,
                        "expiredUrl", retorno),
                "items", List.of(Map.of(
                        "name", "Relatorio completo Preco 2027",
                        "description", "Diagnostico de precificacao IBS/CBS",
                        "quantity", 1,
                        "value", pedido.getValor())));

        try {
            RespostaCheckout resposta = http.post()
                    .uri("/checkouts")
                    .header("access_token", props.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corpo)
                    .retrieve()
                    .body(RespostaCheckout.class);

            if (resposta == null || resposta.id() == null) {
                log.warn("Asaas respondeu sem id de checkout para o pedido {}", pedido.getId());
                return null;
            }
            String link = resposta.link() != null
                    ? resposta.link()
                    : "https://asaas.com/checkoutSession/show?id=" + resposta.id();
            return new CheckoutCriado(resposta.id(), link);
        } catch (RuntimeException e) {
            log.error("Falha ao criar checkout no Asaas para o pedido {}: {}", pedido.getId(), e.getMessage());
            return null;
        }
    }
}
