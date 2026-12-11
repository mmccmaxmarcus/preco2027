package br.com.reformapreco.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record SimulacaoRequest(
        @NotBlank String regime,
        String versaoRegra,
        @DecimalMin("0.0") BigDecimal aliquotaPersonalizada,
        @NotNull @DecimalMin("0.0") BigDecimal margemDesejada,
        @NotEmpty @Valid List<ItemRequest> itens) {

    public record ItemRequest(
            @NotBlank String descricao,
            @NotNull @DecimalMin("0.0") BigDecimal custo,
            @NotNull @DecimalMin("0.01") BigDecimal precoAtual) {
    }
}
