package br.com.reformapreco.api;

import br.com.reformapreco.engine.ResultadoItem;

import java.math.BigDecimal;
import java.util.List;

public record SimulacaoResponse(
        String regime,
        String versaoRegra,
        BigDecimal aliquotaTotal,
        String observacaoRegra,
        BigDecimal margemDesejada,
        List<ResultadoItem> itens) {
}
