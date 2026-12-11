package br.com.reformapreco.api;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.pagamento.asaas")
public record AsaasProperties(
        String apiKey,
        String baseUrl,
        String webhookToken) {

    public boolean configurado() {
        return apiKey != null && !apiKey.isBlank();
    }
}
