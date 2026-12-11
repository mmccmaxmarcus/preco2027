import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { PedidoStatusResponse } from '../../core/models';
import { SimulacaoService } from '../../core/simulacao.service';

@Component({
  selector: 'app-pedido',
  imports: [RouterLink],
  templateUrl: './pedido.html',
})
export class PedidoPage implements OnInit, OnDestroy {
  private readonly route = inject(ActivatedRoute);
  private readonly service = inject(SimulacaoService);

  readonly pedido = signal<PedidoStatusResponse | null>(null);
  readonly erro = signal<string | null>(null);
  private timer?: ReturnType<typeof setInterval>;

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isFinite(id) || id <= 0) {
      this.erro.set('Pedido inválido.');
      return;
    }
    this.carregar(id);
    if (typeof window !== 'undefined') {
      this.timer = setInterval(() => this.carregar(id), 5000);
    }
  }

  ngOnDestroy(): void {
    if (this.timer) {
      clearInterval(this.timer);
    }
  }

  private carregar(id: number): void {
    this.service.statusPedido(id).subscribe({
      next: (pedido) => {
        this.pedido.set(pedido);
        this.erro.set(null);
        if (pedido.pago && this.timer) {
          clearInterval(this.timer);
        }
      },
      error: () => this.erro.set('Não encontramos este pedido.'),
    });
  }
}
