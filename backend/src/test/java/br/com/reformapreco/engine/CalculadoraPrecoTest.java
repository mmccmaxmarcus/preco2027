package br.com.reformapreco.engine;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CalculadoraPrecoTest {

    private static final BigDecimal CBS_MAIS_IBS = new BigDecimal("0.105");

    @Test
    @DisplayName("custo 80 e margem 20% geram preco 110,50 com credito de 10,50")
    void calculoBasico() {
        ItemCalculo item = new ItemCalculo("Camiseta", new BigDecimal("80.00"), new BigDecimal("100.00"));

        ResultadoItem r = CalculadoraPreco.calcular(item, CBS_MAIS_IBS, new BigDecimal("0.20"));

        assertThat(r.liquidoDesejado()).isEqualByComparingTo("100.00");
        assertThat(r.precoSugerido()).isEqualByComparingTo("110.50");
        assertThat(r.creditoComprador()).isEqualByComparingTo("10.50");
        assertThat(r.liquidoAtual()).isEqualByComparingTo("90.50");
        assertThat(r.margemAtualPercentual()).isEqualByComparingTo("0.1160");
        assertThat(r.variacaoPercentual()).isEqualByComparingTo("0.1050");
    }

    @Test
    @DisplayName("preco equivalente por dentro difere do por fora")
    void comparativoPorDentro() {
        ItemCalculo item = new ItemCalculo("Produto", new BigDecimal("80.00"), new BigDecimal("100.00"));

        ResultadoItem r = CalculadoraPreco.calcular(item, CBS_MAIS_IBS, new BigDecimal("0.20"));

        // 100 / (1 - 0,105) = 111,73
        assertThat(r.precoEquivalentePorDentro()).isEqualByComparingTo("111.73");
        assertThat(r.precoEquivalentePorDentro()).isGreaterThan(r.precoSugerido());
    }

    @Test
    @DisplayName("aliquota zero devolve o proprio liquido desejado")
    void aliquotaZero() {
        ItemCalculo item = new ItemCalculo("Produto", new BigDecimal("80.00"), new BigDecimal("100.00"));

        ResultadoItem r = CalculadoraPreco.calcular(item, BigDecimal.ZERO, new BigDecimal("0.20"));

        assertThat(r.precoSugerido()).isEqualByComparingTo("100.00");
        assertThat(r.creditoComprador()).isEqualByComparingTo("0.00");
        assertThat(r.variacaoPercentual()).isEqualByComparingTo("0.0000");
    }

    @Test
    @DisplayName("margem de 100% e rejeitada")
    void margemInvalida() {
        ItemCalculo item = new ItemCalculo("Produto", new BigDecimal("80.00"), new BigDecimal("100.00"));

        assertThatThrownBy(() -> CalculadoraPreco.calcular(item, CBS_MAIS_IBS, BigDecimal.ONE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Margem");
    }

    @Test
    @DisplayName("preco atual zero e rejeitado")
    void precoAtualInvalido() {
        ItemCalculo item = new ItemCalculo("Produto", new BigDecimal("80.00"), BigDecimal.ZERO);

        assertThatThrownBy(() -> CalculadoraPreco.calcular(item, CBS_MAIS_IBS, new BigDecimal("0.20")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Preco atual");
    }

    @Test
    @DisplayName("aliquota de 100% ou mais e rejeitada")
    void aliquotaInvalida() {
        ItemCalculo item = new ItemCalculo("Produto", new BigDecimal("80.00"), new BigDecimal("100.00"));

        assertThatThrownBy(() -> CalculadoraPreco.calcular(item, BigDecimal.ONE, new BigDecimal("0.20")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Aliquota");
    }
}
