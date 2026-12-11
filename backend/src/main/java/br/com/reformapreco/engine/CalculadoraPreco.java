package br.com.reformapreco.engine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Motor de calculo. Regra tributaria e determinista de proposito: nada de IA aqui.
 *
 * <p>IBS/CBS sao calculados "por fora" (sobre o preco, sem estar embutidos).
 * Por isso, para manter um liquido desejado, o preco de tabela passa a ser
 * {@code liquido * (1 + aliquota)}.</p>
 */
public final class CalculadoraPreco {

    private static final int ESCALA_INTERNA = 6;
    private static final int ESCALA_MONETARIA = 2;
    private static final int ESCALA_PERCENTUAL = 4;
    private static final BigDecimal MARGEM_MAXIMA = new BigDecimal("0.99");

    private CalculadoraPreco() {
    }

    public static List<ResultadoItem> simular(List<ItemCalculo> itens, BigDecimal aliquota, BigDecimal margemDesejada) {
        validarAliquota(aliquota);
        validarMargem(margemDesejada);
        return itens.stream()
                .map(item -> calcular(item, aliquota, margemDesejada))
                .toList();
    }

    public static ResultadoItem calcular(ItemCalculo item, BigDecimal aliquota, BigDecimal margemDesejada) {
        validarAliquota(aliquota);
        validarMargem(margemDesejada);
        validarItem(item);

        BigDecimal fatorPorFora = BigDecimal.ONE.add(aliquota);
        BigDecimal um = BigDecimal.ONE;

        BigDecimal liquidoAtual = item.precoAtual().divide(fatorPorFora, ESCALA_INTERNA, RoundingMode.HALF_UP);
        BigDecimal margemAtual = liquidoAtual.subtract(item.custo())
                .divide(liquidoAtual, ESCALA_INTERNA, RoundingMode.HALF_UP);

        BigDecimal liquidoDesejado = item.custo()
                .divide(um.subtract(margemDesejada), ESCALA_INTERNA, RoundingMode.HALF_UP);

        BigDecimal precoSugerido = liquidoDesejado.multiply(fatorPorFora)
                .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        BigDecimal creditoComprador = liquidoDesejado.multiply(aliquota)
                .setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
        BigDecimal variacao = precoSugerido.subtract(item.precoAtual())
                .divide(item.precoAtual(), ESCALA_INTERNA, RoundingMode.HALF_UP);

        // Ilustrativo: preco se o tributo fosse "por dentro", como ICMS/ISS.
        BigDecimal precoEquivalentePorDentro = liquidoDesejado
                .divide(um.subtract(aliquota), ESCALA_MONETARIA, RoundingMode.HALF_UP);

        return new ResultadoItem(
                item.descricao(),
                item.custo().setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP),
                item.precoAtual().setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP),
                liquidoAtual.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP),
                margemAtual.setScale(ESCALA_PERCENTUAL, RoundingMode.HALF_UP),
                liquidoDesejado.setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP),
                precoSugerido,
                creditoComprador,
                variacao.setScale(ESCALA_PERCENTUAL, RoundingMode.HALF_UP),
                precoEquivalentePorDentro);
    }

    private static void validarItem(ItemCalculo item) {
        if (item.custo() == null || item.custo().signum() < 0) {
            throw new IllegalArgumentException("Custo do item \"" + item.descricao() + "\" nao pode ser negativo.");
        }
        if (item.precoAtual() == null || item.precoAtual().signum() <= 0) {
            throw new IllegalArgumentException("Preco atual do item \"" + item.descricao() + "\" deve ser maior que zero.");
        }
    }

    private static void validarAliquota(BigDecimal aliquota) {
        if (aliquota == null || aliquota.signum() < 0 || aliquota.compareTo(BigDecimal.ONE) >= 0) {
            throw new IllegalArgumentException("Aliquota total deve estar entre 0% e 100%.");
        }
    }

    private static void validarMargem(BigDecimal margem) {
        if (margem == null || margem.signum() < 0 || margem.compareTo(MARGEM_MAXIMA) > 0) {
            throw new IllegalArgumentException("Margem desejada deve estar entre 0% e 99%.");
        }
    }
}
