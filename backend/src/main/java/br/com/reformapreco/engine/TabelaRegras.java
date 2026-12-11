package br.com.reformapreco.engine;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Tabela de referencia versionada.
 *
 * <p>Atencao: os valores de 2027 em diante sao <b>estimativas</b> baseadas na
 * aliquota de referencia discutida publicamente. A fonte da verdade e sempre a
 * aliquota informada pelo contador do cliente. A API aceita aliquota
 * personalizada justamente para isso.</p>
 */
public final class TabelaRegras {

    public static final String VERSAO_PADRAO = "2027";

    private static final List<RegraTributaria> REGRAS = List.of(
            new RegraTributaria("2026", LocalDate.of(2026, 1, 1),
                    new BigDecimal("0.0090"), new BigDecimal("0.0010"),
                    "Ano de teste: CBS 0,9% e IBS 0,1%, compensaveis com PIS/COFINS."),
            new RegraTributaria("2027", LocalDate.of(2027, 1, 1),
                    new BigDecimal("0.1120"), new BigDecimal("0.0010"),
                    "CBS cheia (estimativa de referencia) e IBS em teste a 0,1%. PIS/COFINS extintos."),
            new RegraTributaria("2028", LocalDate.of(2028, 1, 1),
                    new BigDecimal("0.1120"), new BigDecimal("0.0010"),
                    "CBS cheia e IBS em teste a 0,1%. A partir de 2029 a aliquota varia por ente: informe manualmente.")
    );

    private TabelaRegras() {
    }

    public static List<RegraTributaria> todas() {
        return REGRAS;
    }

    public static RegraTributaria porVersao(String versao) {
        return REGRAS.stream()
                .filter(r -> r.versao().equals(versao))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Versao de regra desconhecida: " + versao));
    }

    public static RegraTributaria vigenteEm(LocalDate data) {
        RegraTributaria vigente = REGRAS.get(0);
        for (RegraTributaria r : REGRAS) {
            if (!r.inicioVigencia().isAfter(data)) {
                vigente = r;
            }
        }
        return vigente;
    }
}
