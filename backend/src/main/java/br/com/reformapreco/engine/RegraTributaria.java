package br.com.reformapreco.engine;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Uma versao da regra de IBS/CBS. Guardar a vigencia desde o inicio permite
 * trocar aliquotas sem quebrar historico de simulacoes.
 */
public record RegraTributaria(
        String versao,
        LocalDate inicioVigencia,
        BigDecimal aliquotaCbs,
        BigDecimal aliquotaIbs,
        String observacao) {

    public BigDecimal aliquotaTotal() {
        return aliquotaCbs.add(aliquotaIbs);
    }
}
