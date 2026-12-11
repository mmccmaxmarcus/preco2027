import { Injectable } from '@angular/core';
import { SimulacaoResponse } from '../core/models';

@Injectable({ providedIn: 'root' })
export class PdfService {
  async gerar(resultado: SimulacaoResponse, empresa: string | null, cnpj: string | null): Promise<void> {
    const { jsPDF } = await import('jspdf');
    const doc = new jsPDF({ unit: 'mm', format: 'a4' });
    const margem = 15;
    const largura = 180;
    let y = 22;

    doc.setFont('helvetica', 'bold');
    doc.setFontSize(20);
    doc.setTextColor(11, 107, 87);
    doc.text('Preço 2027', margem, y);

    doc.setTextColor(18, 22, 28);
    doc.setFontSize(13);
    doc.text('Diagnóstico de precificação — IBS/CBS', margem, y + 8);
    y += 18;

    doc.setFont('helvetica', 'normal');
    doc.setFontSize(9);
    doc.setTextColor(91, 101, 114);
    doc.text(`Empresa: ${empresa?.trim() || '-'}`, margem, y);
    doc.text(`CNPJ: ${cnpj || '-'}`, margem + 100, y);
    y += 5;
    doc.text(`Emitido em: ${new Date().toLocaleDateString('pt-BR')}`, margem, y);
    doc.text(`Alíquota usada: ${this.percentual(resultado.aliquotaTotal)} (${resultado.versaoRegra})`, margem + 100, y);
    y += 6;
    doc.text(`Regime: ${resultado.regime}`, margem, y);
    doc.text(`Margem desejada: ${this.percentual(resultado.margemDesejada)}`, margem + 100, y);
    y += 12;

    const colunas = [
      { titulo: 'Produto', x: margem, alinhamento: 'left' as const },
      { titulo: 'Preço atual', x: 66, alinhamento: 'right' as const },
      { titulo: 'Sugerido', x: 96, alinhamento: 'right' as const },
      { titulo: 'Variação', x: 120, alinhamento: 'right' as const },
      { titulo: 'Crédito PJ', x: 150, alinhamento: 'right' as const },
      { titulo: 'Margem', x: margem + largura, alinhamento: 'right' as const },
    ];

    const desenharCabecalho = () => {
      doc.setFillColor(246, 247, 249);
      doc.rect(margem, y - 5, largura, 8, 'F');
      doc.setFont('helvetica', 'bold');
      doc.setFontSize(8.5);
      doc.setTextColor(91, 101, 114);
      for (const coluna of colunas) {
        doc.text(coluna.titulo, coluna.x, y, { align: coluna.alinhamento });
      }
      y += 7;
      doc.setFont('helvetica', 'normal');
      doc.setTextColor(18, 22, 28);
    };

    desenharCabecalho();

    for (const item of resultado.itens) {
      if (y > 250) {
        doc.addPage();
        y = 22;
        desenharCabecalho();
      }
      const nome = item.descricao.length > 28 ? `${item.descricao.slice(0, 27)}…` : item.descricao;
      doc.setFontSize(9);
      doc.text(nome, colunas[0].x, y);
      doc.text(this.moeda(item.precoAtual), colunas[1].x, y, { align: 'right' });
      doc.setFont('helvetica', 'bold');
      doc.setTextColor(11, 107, 87);
      doc.text(this.moeda(item.precoSugerido), colunas[2].x, y, { align: 'right' });
      doc.setFont('helvetica', 'normal');
      doc.setTextColor(18, 22, 28);
      doc.text(this.percentual(item.variacaoPercentual), colunas[3].x, y, { align: 'right' });
      doc.text(this.moeda(item.creditoComprador), colunas[4].x, y, { align: 'right' });
      doc.text(this.percentual(item.margemAtualPercentual), colunas[5].x, y, { align: 'right' });
      y += 7;
      doc.setDrawColor(227, 231, 236);
      doc.line(margem, y - 4, margem + largura, y - 4);
    }

    y += 6;
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(11);
    doc.text('Como ler este diagnóstico', margem, y);
    y += 6;

    doc.setFont('helvetica', 'normal');
    doc.setFontSize(9);
    doc.setTextColor(60, 68, 78);
    const variacaoMedia = this.media(resultado.itens.map((item) => item.variacaoPercentual));
    const linhas = [
      `O preço sugerido mantém a margem desejada sobre o custo, já com o tributo destacado "por fora".`,
      `Reajuste médio necessário na carteira analisada: ${this.percentual(variacaoMedia)}.`,
      `O valor em "Crédito PJ" é o tributo que o comprador pessoa jurídica pode apropriar.`,
      `Preço se o tributo fosse "por dentro" (como ICMS/ISS): referência de comparação no relatório completo.`,
    ];
    for (const linha of linhas) {
      const quebradas = doc.splitTextToSize(`• ${linha}`, largura);
      doc.text(quebradas, margem, y);
      y += quebradas.length * 5 + 1;
    }

    y += 6;
    doc.setFont('helvetica', 'italic');
    doc.setFontSize(8);
    doc.setTextColor(120, 128, 138);
    doc.text('Simulação. Alíquotas de referência são estimativas e mudam por lei.', margem, y);
    doc.text('Não substitui a apuração contábil. Informe a alíquota do seu contador.', margem, y + 4.5);

    doc.save('diagnostico-preco-2027.pdf');
  }

  private moeda(valor: number): string {
    return `R$ ${(valor ?? 0).toLocaleString('pt-BR', { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;
  }

  private percentual(valor: number): string {
    return `${((valor ?? 0) * 100).toLocaleString('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 1 })}%`;
  }

  private media(valores: number[]): number {
    return valores.length === 0 ? 0 : valores.reduce((soma, valor) => soma + valor, 0) / valores.length;
  }
}
