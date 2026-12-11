package br.com.reformapreco.api;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "app.pagamento")
public record PagamentoProperties(
        BigDecimal valorRelatorio,
        String linkCheckout,
        String pixChave,
        String frontendUrl) {
}
