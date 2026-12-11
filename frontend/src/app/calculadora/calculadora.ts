import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { ItemForm, SimulacaoEnvio, SimulacaoResponse } from '../core/models';
import { PdfService } from '../core/pdf.service';
import { SimulacaoService } from '../core/simulacao.service';

@Component({
  selector: 'app-calculadora',
  imports: [FormsModule],
  templateUrl: './calculadora.html',
})
export class Calculadora {
  private readonly service = inject(SimulacaoService);
  private readonly pdf = inject(PdfService);

  readonly precoRelatorio = 197;

  readonly regimes = [
    { valor: 'SIMPLES', rotulo: 'Simples Nacional' },
    { valor: 'SIMPLES_HIBRIDO', rotulo: 'Simples Híbrido (IBS/CBS no regular)' },
    { valor: 'LUCRO_PRESUMIDO', rotulo: 'Lucro Presumido' },
    { valor: 'LUCRO_REAL', rotulo: 'Lucro Real' },
  ];

  readonly versoes = [
    { valor: '2026', rotulo: '2026 — teste (1,0%)' },
    { valor: '2027', rotulo: '2027 — CBS cheia + IBS teste' },
    { valor: '2028', rotulo: '2028 — CBS cheia + IBS teste' },
  ];

  readonly regime = signal('SIMPLES_HIBRIDO');
  readonly versaoRegra = signal('2027');
  readonly aliquotaPersonalizada = signal<number | null>(null);
  readonly margem = signal(20);
  readonly itens = signal<ItemForm[]>([{ descricao: 'Produto 1', custo: 80, precoAtual: 100 }]);

  readonly resultado = signal<SimulacaoResponse | null>(null);
  readonly erro = signal<string | null>(null);
  readonly carregando = signal(false);

  readonly lead = signal({ nome: '', email: '', cnpj: '', empresa: '' });
  readonly desbloqueado = signal(false);
  readonly salvandoLead = signal(false);
  readonly erroLead = signal<string | null>(null);

  readonly comprando = signal(false);
  readonly pedidoMensagem = signal<string | null>(null);
  private readonly ultimaEntrada = signal<SimulacaoEnvio | null>(null);

  readonly totalAtual = computed(() =>
    this.itens().reduce((total, item) => total + (Number(item.precoAtual) || 0), 0),
  );

  adicionar(): void {
    this.itens.update((itens) => [
      ...itens,
      { descricao: `Produto ${itens.length + 1}`, custo: null, precoAtual: null },
    ]);
  }

  remover(indice: number): void {
    this.itens.update((itens) => itens.filter((_, i) => i !== indice));
  }

  atualizarTexto(indice: number, campo: 'descricao', valor: string): void {
    this.atualizar(indice, campo, valor);
  }

  atualizarNumero(indice: number, campo: 'custo' | 'precoAtual', valor: unknown): void {
    this.atualizar(indice, campo, this.normalizarNumero(valor));
  }

  normalizarNumero(valor: unknown): number | null {
    if (valor === '' || valor === null || valor === undefined) {
      return null;
    }
    const numero = Number(valor);
    return Number.isFinite(numero) ? numero : null;
  }

  private atualizar(indice: number, campo: keyof ItemForm, valor: string | number | null): void {
    this.itens.update((itens) =>
      itens.map((item, i) => (i === indice ? { ...item, [campo]: valor } : item)),
    );
  }

  async calcular(): Promise<void> {
    this.erro.set(null);
    this.pedidoMensagem.set(null);

    const itens = this.itens()
      .filter((item) => item.descricao.trim().length > 0)
      .map((item) => ({
        descricao: item.descricao.trim(),
        custo: Number(item.custo ?? 0),
        precoAtual: Number(item.precoAtual ?? 0),
      }));

    if (itens.length === 0) {
      this.erro.set('Inclua ao menos um produto.');
      return;
    }
    if (itens.some((item) => !(item.precoAtual > 0))) {
      this.erro.set('O preço atual precisa ser maior que zero em todos os produtos.');
      return;
    }

    const aliquota = this.aliquotaPersonalizada();
    const entrada: SimulacaoEnvio = {
      regime: this.regime(),
      versaoRegra: aliquota == null ? this.versaoRegra() : null,
      aliquotaPersonalizada: aliquota == null ? null : aliquota / 100,
      margemDesejada: this.margem() / 100,
      itens,
    };

    this.carregando.set(true);
    try {
      const resposta = await firstValueFrom(this.service.simular(entrada));
      this.ultimaEntrada.set(entrada);
      this.resultado.set(resposta);
    } catch (erro) {
      this.erro.set(this.mensagemErro(erro));
    } finally {
      this.carregando.set(false);
    }
  }

  atualizarLead(campo: 'nome' | 'email' | 'cnpj' | 'empresa', valor: string): void {
    const tratado = campo === 'cnpj' ? this.mascaraCnpj(valor) : valor;
    this.lead.update((lead) => ({ ...lead, [campo]: tratado }));
  }

  mascaraCnpj(valor: string): string {
    return valor
      .replace(/\D/g, '')
      .slice(0, 14)
      .replace(/^(\d{2})(\d)/, '$1.$2')
      .replace(/^(\d{2})\.(\d{3})(\d)/, '$1.$2.$3')
      .replace(/\.(\d{3})(\d)/, '.$1/$2')
      .replace(/(\d{4})(\d)/, '$1-$2');
  }

  async liberar(): Promise<void> {
    this.erroLead.set(null);
    const lead = this.lead();

    if (!lead.nome.trim() || !lead.email.includes('@') || lead.cnpj.replace(/\D/g, '').length !== 14) {
      this.erroLead.set('Preencha nome, e-mail válido e CNPJ.');
      return;
    }

    this.salvandoLead.set(true);
    try {
      await firstValueFrom(
        this.service.criarLead({
          nome: lead.nome.trim(),
          email: lead.email.trim(),
          cnpj: lead.cnpj,
          empresa: lead.empresa.trim() || null,
        }),
      );
      this.desbloqueado.set(true);
    } catch (erro) {
      this.erroLead.set(this.mensagemErro(erro) ?? 'Não foi possível liberar agora. Tente de novo.');
    } finally {
      this.salvandoLead.set(false);
    }
  }

  async baixarPdf(): Promise<void> {
    const resultado = this.resultado();
    if (!resultado) {
      return;
    }
    await this.pdf.gerar(resultado, this.lead().empresa, this.lead().cnpj);
  }

  async comprar(): Promise<void> {
    this.pedidoMensagem.set(null);
    this.comprando.set(true);
    try {
      const pedido = await firstValueFrom(
        this.service.criarPedido({
          email: this.lead().email,
          cnpj: this.lead().cnpj,
          simulacao: this.ultimaEntrada() ?? undefined,
        }),
      );
      if (pedido.checkoutUrl) {
        window.location.href = pedido.checkoutUrl;
        return;
      }
      this.pedidoMensagem.set(pedido.mensagem);
    } catch (erro) {
      this.pedidoMensagem.set(this.mensagemErro(erro) ?? 'Não foi possível iniciar a compra.');
    } finally {
      this.comprando.set(false);
    }
  }

  private mensagemErro(erro: unknown): string {
    const resposta = erro as { error?: { erro?: string }; message?: string };
    return resposta?.error?.erro ?? 'Não foi possível concluir. O backend está rodando na porta 8080?';
  }

  moeda(valor: number | null | undefined): string {
    return (valor ?? 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' });
  }

  percentual(valor: number | null | undefined): string {
    return `${((valor ?? 0) * 100).toLocaleString('pt-BR', {
      minimumFractionDigits: 1,
      maximumFractionDigits: 1,
    })}%`;
  }
}
