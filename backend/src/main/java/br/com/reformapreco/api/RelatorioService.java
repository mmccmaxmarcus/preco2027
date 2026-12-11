package br.com.reformapreco.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import br.com.reformapreco.engine.CalculadoraPreco;
import br.com.reformapreco.engine.ItemCalculo;
import br.com.reformapreco.engine.RegraTributaria;
import br.com.reformapreco.engine.ResultadoItem;
import br.com.reformapreco.engine.TabelaRegras;

@Service
public class RelatorioService {

    private static final Color VERDE = new Color(11, 107, 87);
    private static final Color TEXTO = new Color(18, 22, 28);
    private static final Color CINZA = new Color(91, 101, 114);
    private static final Color LINHA = new Color(227, 231, 236);
    private static final Locale BR = new Locale("pt", "BR");

    private final ObjectMapper objectMapper;

    public RelatorioService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public record Dados(
            Pedido pedido,
            SimulacaoEntrada entrada,
            BigDecimal aliquota,
            String versaoRegra,
            String observacao,
            List<ResultadoItem> itens,
            BigDecimal totalAtual,
            BigDecimal totalSugerido,
            BigDecimal variacaoPonderada,
            BigDecimal margemManterPreco) {
    }

    public Dados montar(Pedido pedido) {
        if (pedido.getSimulacaoJson() == null || pedido.getSimulacaoJson().isBlank()) {
            throw new IllegalStateException("Pedido sem simulacao vinculada.");
        }
        try {
            SimulacaoEntrada entrada = objectMapper.readValue(pedido.getSimulacaoJson(), SimulacaoEntrada.class);

            BigDecimal aliquota;
            String versao;
            String observacao;
            if (entrada.aliquotaPersonalizada() != null) {
                aliquota = entrada.aliquotaPersonalizada();
                versao = "personalizada";
                observacao = "Aliquota informada manualmente pelo cliente.";
            } else {
                RegraTributaria regra = TabelaRegras.porVersao(
                        entrada.versaoRegra() == null || entrada.versaoRegra().isBlank()
                                ? TabelaRegras.VERSAO_PADRAO
                                : entrada.versaoRegra());
                aliquota = regra.aliquotaTotal();
                versao = regra.versao();
                observacao = regra.observacao();
            }

            List<ItemCalculo> calculos = entrada.itens().stream()
                    .map(i -> new ItemCalculo(i.descricao(), i.custo(), i.precoAtual()))
                    .toList();

            List<ResultadoItem> itens = CalculadoraPreco.simular(calculos, aliquota, entrada.margemDesejada())
                    .stream()
                    .sorted(Comparator.comparing(ResultadoItem::precoAtual).reversed())
                    .toList();

            BigDecimal totalAtual = somar(itens, ResultadoItem::precoAtual);
            BigDecimal totalSugerido = somar(itens, ResultadoItem::precoSugerido);
            BigDecimal variacao = totalAtual.signum() == 0
                    ? BigDecimal.ZERO
                    : totalSugerido.subtract(totalAtual).divide(totalAtual, 6, RoundingMode.HALF_UP);

            BigDecimal liquidoTotal = somar(itens, ResultadoItem::liquidoAtual);
            BigDecimal custoTotal = somar(itens, ResultadoItem::custo);
            BigDecimal margemManterPreco = liquidoTotal.signum() == 0
                    ? BigDecimal.ZERO
                    : liquidoTotal.subtract(custoTotal).divide(liquidoTotal, 6, RoundingMode.HALF_UP);

            return new Dados(pedido, entrada, aliquota, versao, observacao, itens,
                    totalAtual, totalSugerido, variacao, margemManterPreco);
        } catch (IOException e) {
            throw new IllegalStateException("Simulacao invalida no pedido " + pedido.getId(), e);
        }
    }

    public String gerarCsv(Pedido pedido) {
        Dados dados = montar(pedido);
        StringBuilder csv = new StringBuilder();
        csv.append("Produto;Custo;Preco atual;Liquido atual;Margem atual;Preco sugerido;Variacao;Credito PJ;Preco por dentro\n");
        for (ResultadoItem item : dados.itens()) {
            csv.append(csvTexto(item.descricao())).append(';')
                    .append(numero(item.custo())).append(';')
                    .append(numero(item.precoAtual())).append(';')
                    .append(numero(item.liquidoAtual())).append(';')
                    .append(percentualNumero(item.margemAtualPercentual())).append(';')
                    .append(numero(item.precoSugerido())).append(';')
                    .append(percentualNumero(item.variacaoPercentual())).append(';')
                    .append(numero(item.creditoComprador())).append(';')
                    .append(numero(item.precoEquivalentePorDentro())).append('\n');
        }
        csv.append("TOTAL;;;;;").append(numero(dados.totalSugerido())).append(';')
                .append(percentualNumero(dados.variacaoPonderada())).append(";;\n");
        return csv.toString();
    }

    public byte[] gerarPdf(Pedido pedido) {
        Dados dados = montar(pedido);
        Document documento = new Document(PageSize.A4, 42, 42, 42, 42);
        ByteArrayOutputStream saida = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(documento, saida);
            documento.open();

            Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, VERDE);
            Font subtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, TEXTO);
            Font secao = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, TEXTO);
            Font corpo = FontFactory.getFont(FontFactory.HELVETICA, 9.5f, new Color(60, 68, 78));
            Font pequena = FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(120, 128, 138));
            Font rotulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, CINZA);

            Paragraph marca = new Paragraph("Preço 2027", titulo);
            marca.setSpacingAfter(2);
            documento.add(marca);
            documento.add(new Paragraph("Relatório completo de precificação — IBS/CBS", subtitulo));

            Paragraph meta = new Paragraph();
            meta.setSpacingBefore(10);
            meta.add(new Phrase("Pedido #" + dados.pedido().getId()
                    + "   ·   Emitido em " + data(dados.pedido().getCriadoEm())
                    + "   ·   Regime " + dados.entrada().regime() + "\n", corpo));
            meta.add(new Phrase("E-mail: " + dados.pedido().getEmail()
                    + "   ·   CNPJ: " + dados.pedido().getCnpj() + "\n", corpo));
            meta.add(new Phrase("Alíquota usada: " + percentual(dados.aliquota())
                    + " (" + dados.versaoRegra() + ")   ·   Margem desejada: "
                    + percentual(dados.entrada().margemDesejada()), corpo));
            documento.add(meta);

            documento.add(espaco());
            documento.add(new Paragraph("Resumo executivo", secao));
            documento.add(new Paragraph(
                    "Sua carteira analisada tem " + dados.itens().size()
                            + " produto(s), somando " + moeda(dados.totalAtual())
                            + " em preço de tabela. Para manter a margem desejada com a nova carga, o total precisa ir para "
                            + moeda(dados.totalSugerido()) + " — um reajuste médio ponderado de "
                            + percentual(dados.variacaoPonderada()) + ".",
                    corpo));

            PdfPTable resumo = new PdfPTable(new float[]{1f, 1f, 1f});
            resumo.setWidthPercentage(100);
            resumo.setSpacingBefore(10);
            resumo.addCell(destaque("Preço total atual", moeda(dados.totalAtual())));
            resumo.addCell(destaque("Preço total sugerido", moeda(dados.totalSugerido())));
            resumo.addCell(destaque("Se mantiver o preço", "margem de " + percentual(dados.margemManterPreco())));
            documento.add(resumo);

            documento.add(espaco());
            documento.add(new Paragraph("Plano de reajuste por produto", secao));
            documento.add(new Paragraph(
                    "Ordenado por preço atual (os primeiros são os que mais impactam o caixa).",
                    pequena));
            documento.add(tabelaItens(dados, rotulo, corpo));

            documento.add(espaco());
            documento.add(new Paragraph("Cenários", secao));
            documento.add(tabelaCenarios(dados, rotulo, corpo));

            documento.add(espaco());
            documento.add(new Paragraph("Como ler este relatório", secao));
            for (String linha : recomendacoes(dados)) {
                Paragraph item = new Paragraph("• " + linha, corpo);
                item.setSpacingAfter(3);
                documento.add(item);
            }

            documento.add(espaco());
            Paragraph nota = new Paragraph(
                    "Simulação. As alíquotas de referência são estimativas e mudam por lei. "
                            + "O cálculo considera apenas o efeito \"por fora\" de IBS/CBS; ICMS, ISS e créditos "
                            + "sobre compras não entram na conta. Este relatório não substitui a apuração contábil.",
                    pequena);
            documento.add(nota);

            documento.close();
            return saida.toByteArray();
        } catch (Exception e) {
            if (documento.isOpen()) {
                documento.close();
            }
            throw new IllegalStateException("Falha ao gerar o PDF do pedido " + pedido.getId(), e);
        }
    }

    private PdfPTable tabelaItens(Dados dados, Font rotulo, Font corpo) {
        PdfPTable tabela = new PdfPTable(new float[]{3.2f, 1.4f, 1.5f, 1.4f, 1.4f, 1.4f});
        tabela.setWidthPercentage(100);
        tabela.setSpacingBefore(8);

        for (String titulo : List.of("Produto", "Custo", "Preço atual", "Sugerido", "Variação", "Crédito PJ")) {
            PdfPCell celula = new PdfPCell(new Phrase(titulo, rotulo));
            celula.setBorder(Rectangle.BOTTOM);
            celula.setBorderColor(LINHA);
            celula.setPaddingBottom(5);
            tabela.addCell(celula);
        }

        for (ResultadoItem item : dados.itens()) {
            tabela.addCell(celulaTexto(item.descricao(), corpo, Element.ALIGN_LEFT));
            tabela.addCell(celulaTexto(moeda(item.custo()), corpo, Element.ALIGN_RIGHT));
            tabela.addCell(celulaTexto(moeda(item.precoAtual()), corpo, Element.ALIGN_RIGHT));
            tabela.addCell(celulaTexto(moeda(item.precoSugerido()),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, VERDE), Element.ALIGN_RIGHT));
            tabela.addCell(celulaTexto(percentual(item.variacaoPercentual()), corpo, Element.ALIGN_RIGHT));
            tabela.addCell(celulaTexto(moeda(item.creditoComprador()), corpo, Element.ALIGN_RIGHT));
        }
        return tabela;
    }

    private PdfPTable tabelaCenarios(Dados dados, Font rotulo, Font corpo) {
        BigDecimal parcial = dados.totalAtual()
                .add(dados.totalSugerido().subtract(dados.totalAtual()).multiply(new BigDecimal("0.5")));

        PdfPTable tabela = new PdfPTable(new float[]{2.2f, 2f, 2f});
        tabela.setWidthPercentage(100);
        tabela.setSpacingBefore(8);

        for (String titulo : List.of("Cenário", "Preço total", "Efeito")) {
            PdfPCell celula = new PdfPCell(new Phrase(titulo, rotulo));
            celula.setBorder(Rectangle.BOTTOM);
            celula.setBorderColor(LINHA);
            celula.setPaddingBottom(5);
            tabela.addCell(celula);
        }

        tabela.addCell(celulaTexto("Manter a margem", corpo, Element.ALIGN_LEFT));
        tabela.addCell(celulaTexto(moeda(dados.totalSugerido()), corpo, Element.ALIGN_RIGHT));
        tabela.addCell(celulaTexto("margem de " + percentual(dados.entrada().margemDesejada()), corpo, Element.ALIGN_LEFT));

        tabela.addCell(celulaTexto("Manter o preço", corpo, Element.ALIGN_LEFT));
        tabela.addCell(celulaTexto(moeda(dados.totalAtual()), corpo, Element.ALIGN_RIGHT));
        tabela.addCell(celulaTexto("margem cai para " + percentual(dados.margemManterPreco()), corpo, Element.ALIGN_LEFT));

        tabela.addCell(celulaTexto("Reajuste parcial (50%)", corpo, Element.ALIGN_LEFT));
        tabela.addCell(celulaTexto(moeda(parcial), corpo, Element.ALIGN_RIGHT));
        tabela.addCell(celulaTexto("meio caminho entre os dois", corpo, Element.ALIGN_LEFT));

        return tabela;
    }

    private List<String> recomendacoes(Dados dados) {
        ResultadoItem maior = dados.itens().isEmpty() ? null : dados.itens().get(0);
        String primeiro = maior == null
                ? "Comece pelos produtos de maior faturamento."
                : "Comece por \"" + maior.descricao() + "\" (" + moeda(maior.precoAtual())
                        + "), que concentra o maior impacto no caixa.";

        return List.of(
                primeiro,
                "O preço sugerido já vem com o tributo destacado \"por fora\"; o líquido é o que sobra para cobrir custo e margem.",
                "O crédito do cliente PJ é o tributo destacado na nota e pode reduzir a resistência ao reajuste.",
                "Compare o preço sugerido com o concorrente antes de publicar: um reajuste pode ser absorvido pelo crédito.",
                "Revise a tabela com seu contador antes de aplicar, principalmente se houver contratos em andamento.");
    }

    private PdfPCell destaque(String rotulo, String valor) {
        Paragraph p = new Paragraph();
        p.add(new Phrase(rotulo.toUpperCase() + "\n", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7.5f, CINZA)));
        p.add(new Phrase(valor, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, TEXTO)));
        PdfPCell celula = new PdfPCell(p);
        celula.setBorder(Rectangle.NO_BORDER);
        celula.setBackgroundColor(new Color(246, 247, 249));
        celula.setPadding(10);
        return celula;
    }

    private PdfPCell celulaTexto(String texto, Font fonte, int alinhamento) {
        PdfPCell celula = new PdfPCell(new Phrase(texto, fonte));
        celula.setBorder(Rectangle.BOTTOM);
        celula.setBorderColor(LINHA);
        celula.setPaddingTop(6);
        celula.setPaddingBottom(6);
        celula.setHorizontalAlignment(alinhamento);
        return celula;
    }

    private Paragraph espaco() {
        Paragraph p = new Paragraph(" ");
        p.setSpacingAfter(8);
        return p;
    }

    private BigDecimal somar(List<ResultadoItem> itens, java.util.function.Function<ResultadoItem, BigDecimal> campo) {
        return itens.stream().map(campo).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String moeda(BigDecimal valor) {
        return "R$ " + valor.setScale(2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }

    private String percentual(BigDecimal fracao) {
        return String.format(BR, "%.1f%%", fracao.multiply(new BigDecimal("100")).doubleValue());
    }

    private String percentualNumero(BigDecimal fracao) {
        return String.format(BR, "%.1f", fracao.multiply(new BigDecimal("100")).doubleValue());
    }

    private String numero(BigDecimal valor) {
        return String.format(BR, "%.2f", valor.doubleValue());
    }

    private String csvTexto(String texto) {
        if (texto == null) {
            return "";
        }
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    private String data(java.time.Instant instante) {
        return DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                .withZone(ZoneId.of("America/Sao_Paulo"))
                .format(instante);
    }
}
