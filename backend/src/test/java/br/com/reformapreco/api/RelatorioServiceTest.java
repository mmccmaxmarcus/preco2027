package br.com.reformapreco.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class RelatorioServiceTest {

    private static final String SIMULACAO = """
            {
              "regime": "SIMPLES_HIBRIDO",
              "versaoRegra": "2027",
              "margemDesejada": 0.20,
              "itens": [
                { "descricao": "Camiseta", "custo": 80.00, "precoAtual": 100.00 },
                { "descricao": "Caneca", "custo": 30.00, "precoAtual": 40.00 }
              ]
            }
            """;

    @Autowired
    private RelatorioService service;

    private Pedido pedido() {
        Pedido pedido = new Pedido("maria@exemplo.com.br", "11222333000181", new BigDecimal("197.00"));
        pedido.guardarSimulacao(SIMULACAO);
        return pedido;
    }

    @Test
    @DisplayName("gera um PDF valido")
    void geraPdf() {
        byte[] pdf = service.gerarPdf(pedido());

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
    }

    @Test
    @DisplayName("gera CSV com os produtos e o total")
    void geraCsv() {
        String csv = service.gerarCsv(pedido());

        assertThat(csv).contains("Camiseta");
        assertThat(csv).contains("Caneca");
        assertThat(csv).contains("111,30");
        assertThat(csv).contains("TOTAL");
    }

    @Test
    @DisplayName("resumo calcula variacao ponderada e margem")
    void resumo() {
        RelatorioService.Dados dados = service.montar(pedido());

        assertThat(dados.itens()).hasSize(2);
        assertThat(dados.totalAtual()).isEqualByComparingTo("140.00");
        assertThat(dados.totalSugerido()).isEqualByComparingTo("153.04");
        assertThat(dados.variacaoPonderada()).isGreaterThan(new BigDecimal("0.09"));
    }

    @Test
    @DisplayName("pedido sem simulacao falha com mensagem clara")
    void semSimulacao() {
        Pedido pedido = new Pedido("a@b.com", "11222333000181", new BigDecimal("197.00"));

        assertThatThrownBy(() -> service.gerarPdf(pedido))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("simulacao");
    }
}
