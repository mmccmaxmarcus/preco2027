package br.com.reformapreco.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * Cópia da simulação enviada pelo frontend, guardada no pedido para gerar o
 * relatório completo depois do pagamento.
 */
public record SimulacaoEntrada(
        @NotBlank String regime,
        String versaoRegra,
        @DecimalMin("0.0") BigDecimal aliquotaPersonalizada,
        @NotNull @DecimalMin("0.0") BigDecimal margemDesejada,
        @NotEmpty @Valid List<ItemEntrada> itens) {

    public record ItemEntrada(
            @NotBlank String descricao,
            @NotNull @DecimalMin("0.0") BigDecimal custo,
            @NotNull @DecimalMin("0.01") BigDecimal precoAtual) {
    }
}
