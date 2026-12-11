package br.com.reformapreco.api;

import java.math.BigDecimal;

public record PedidoStatusResponse(
        Long id,
        String status,
        BigDecimal valor,
        boolean pago,
        String downloadUrl) {
}
