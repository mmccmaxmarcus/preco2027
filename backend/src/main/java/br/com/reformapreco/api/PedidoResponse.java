package br.com.reformapreco.api;

import java.math.BigDecimal;

public record PedidoResponse(
        Long id,
        BigDecimal valor,
        String checkoutUrl,
        String mensagem) {
}
