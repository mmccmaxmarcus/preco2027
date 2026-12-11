package br.com.reformapreco.engine;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Tabela de referencia versionada.
 *
 * <p><b>Fonte da verdade:</b> a aliquota informada pelo contador do cliente. A API aceita
 * aliquota personalizada justamente por isso.</p>
 *
 * <p>Valores de 2027: CBS de 10,4% (referencia de 10,5% fixada pelo Senado na Resolucao
 * nº 61/2026, menos 0,1 ponto do art. 347 da LC 214/2025) somada ao IBS de teste de 0,1%
 * (0,05% estadual + 0,05% municipal, art. 344). Total: 10,5%.</p>
 *
 * <p>O modelo considera apenas o efeito "por fora" de IBS/CBS. ICMS e ISS continuam em vigor
 * ate 2032 e nao entram nesta conta; reducoes de aliquota por setor e creditos sobre compras
 * tambem nao. Use como direcao, nao como apuracao.</p>
 */
public final class TabelaRegras {

    public static final String VERSAO_PADRAO = "2027";

    private static final List<RegraTributaria> REGRAS = List.of(
            new RegraTributaria("2026", LocalDate.of(2026, 1, 1),
                    new BigDecimal("0.0090"), new BigDecimal("0.0010"),
                    "Ano de teste: CBS 0,9% e IBS 0,1%, compensaveis com PIS/COFINS (ADCT art. 125)."),
            new RegraTributaria("2027", LocalDate.of(2027, 1, 1),
                    new BigDecimal("0.1040"), new BigDecimal("0.0010"),
                    "CBS 10,4% (referencia de 10,5% da Resolucao 61/2026, menos 0,1 p.p.) + IBS de teste 0,1%."),
            new RegraTributaria("2028", LocalDate.of(2028, 1, 1),
                    new BigDecimal("0.1040"), new BigDecimal("0.0010"),
                    "Estimativa: referencia de 2027 mantida. O Senado fixa a de 2028 no fim de 2027; de 2029 em diante, informe a aliquota.")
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
