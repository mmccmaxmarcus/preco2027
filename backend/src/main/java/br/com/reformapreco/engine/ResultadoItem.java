package br.com.reformapreco.engine;

import java.math.BigDecimal;

/**
 * Resultado por produto.
 *
 * <ul>
 *   <li>{@code liquidoAtual}: o que sobra do preco atual depois de destacar o tributo "por fora".</li>
 *   <li>{@code precoSugerido}: preco necessario para manter a margem desejada sobre o custo.</li>
 *   <li>{@code creditoComprador}: tributo destacado, que o cliente PJ pode tomar como credito.</li>
 *   <li>{@code precoEquivalentePorDentro}: comparativo ilustrativo com a logica antiga (ICMS/ISS).</li>
 * </ul>
 */
public record ResultadoItem(
        String descricao,
        BigDecimal custo,
        BigDecimal precoAtual,
        BigDecimal liquidoAtual,
        BigDecimal margemAtualPercentual,
        BigDecimal liquidoDesejado,
        BigDecimal precoSugerido,
        BigDecimal creditoComprador,
        BigDecimal variacaoPercentual,
        BigDecimal precoEquivalentePorDentro) {
}
