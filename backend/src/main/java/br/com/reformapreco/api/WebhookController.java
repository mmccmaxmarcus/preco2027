package br.com.reformapreco.api;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Recebe os eventos do Asaas.
 *
 * <p>A assinatura do webhook e o {@code authToken} configurado no painel do Asaas, que chega
 * no header {@code asaas-access-token}. Se nenhum token estiver configurado no ambiente, o
 * endpoint aceita a chamada (apenas para desenvolvimento).</p>
 */
@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

    private static final Logger log = LoggerFactory.getLogger(WebhookController.class);

    private final PedidoRepository repository;
    private final AsaasProperties asaas;
    private final EmailService emailService;
    private final int tokenDias;

    public WebhookController(PedidoRepository repository,
                             AsaasProperties asaas,
                             EmailService emailService,
                             @Value("${app.relatorio.token-dias:7}") int tokenDias) {
        this.repository = repository;
        this.asaas = asaas;
        this.emailService = emailService;
        this.tokenDias = tokenDias;
    }

    @PostMapping("/asaas")
    public ResponseEntity<Void> asaas(
            @RequestHeader(value = "asaas-access-token", required = false) String token,
            @RequestBody JsonNode evento) {

        if (!tokenValido(token)) {
            log.warn("Webhook Asaas recusado: token invalido.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String tipo = evento.path("event").asText("");
        String checkoutId = evento.path("checkout").path("id").asText(null);

        if (checkoutId != null) {
            repository.findByAsaasCheckoutId(checkoutId).ifPresent(pedido -> {
                boolean pagoAgora = false;
                switch (tipo) {
                    case "CHECKOUT_PAID" -> {
                        if (pedido.getStatus() != Pedido.Status.PAGO) {
                            pedido.marcarPago();
                            pedido.gerarToken(tokenDias);
                            pagoAgora = true;
                        }
                    }
                    case "CHECKOUT_CANCELED", "CHECKOUT_EXPIRED" -> pedido.cancelar();
                    default -> {
                        return;
                    }
                }
                repository.save(pedido);
                log.info("Pedido {} atualizado pelo evento {}", pedido.getId(), tipo);

                if (pagoAgora) {
                    emailService.enviarRelatorio(pedido, pedido.getDownloadToken());
                }
            });
        }

        return ResponseEntity.ok().build();
    }

    private boolean tokenValido(String token) {
        String esperado = asaas.webhookToken();
        if (esperado == null || esperado.isBlank()) {
            return true;
        }
        return esperado.equals(token);
    }
}
