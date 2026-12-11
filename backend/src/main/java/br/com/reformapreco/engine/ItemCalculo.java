package br.com.reformapreco.engine;

import java.math.BigDecimal;

public record ItemCalculo(String descricao, BigDecimal custo, BigDecimal precoAtual) {
}
