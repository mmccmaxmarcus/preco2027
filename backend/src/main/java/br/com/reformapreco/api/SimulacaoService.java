package br.com.reformapreco.api;

import br.com.reformapreco.engine.CalculadoraPreco;
import br.com.reformapreco.engine.ItemCalculo;
import br.com.reformapreco.engine.RegraTributaria;
import br.com.reformapreco.engine.ResultadoItem;
import br.com.reformapreco.engine.TabelaRegras;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SimulacaoService {

    public SimulacaoResponse simular(SimulacaoRequest request) {
        RegimeTributario regime = RegimeTributario.from(request.regime());

        if (request.itens() == null || request.itens().isEmpty()) {
            throw new IllegalArgumentException("Informe ao menos um item para simular.");
        }

        BigDecimal aliquota;
        String versao;
        String observacao;

        if (request.aliquotaPersonalizada() != null) {
            aliquota = request.aliquotaPersonalizada();
            versao = "personalizada";
            observacao = "Aliquota informada manualmente pelo usuario.";
        } else {
            RegraTributaria regra = TabelaRegras.porVersao(
                    request.versaoRegra() == null || request.versaoRegra().isBlank()
                            ? TabelaRegras.VERSAO_PADRAO
                            : request.versaoRegra());
            aliquota = regra.aliquotaTotal();
            versao = regra.versao();
            observacao = regra.observacao();
        }

        List<ItemCalculo> itens = request.itens().stream()
                .map(i -> new ItemCalculo(i.descricao(), i.custo(), i.precoAtual()))
                .toList();

        List<ResultadoItem> resultados = CalculadoraPreco.simular(itens, aliquota, request.margemDesejada());

        return new SimulacaoResponse(
                regime.name(),
                versao,
                aliquota,
                observacao,
                request.margemDesejada(),
                resultados);
    }
}
