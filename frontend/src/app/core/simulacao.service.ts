import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import {
  LeadRequest,
  PedidoRequest,
  PedidoResponse,
  PedidoStatusResponse,
  Regra,
  SimulacaoRequest,
  SimulacaoResponse,
} from './models';

@Injectable({ providedIn: 'root' })
export class SimulacaoService {
  private readonly http = inject(HttpClient);

  simular(request: SimulacaoRequest): Observable<SimulacaoResponse> {
    return this.http.post<SimulacaoResponse>('/api/simulacao', request);
  }

  regras(): Observable<Regra[]> {
    return this.http.get<Regra[]>('/api/regras');
  }

  criarLead(request: LeadRequest): Observable<{ id: number }> {
    return this.http.post<{ id: number }>('/api/leads', request);
  }

  criarPedido(request: PedidoRequest): Observable<PedidoResponse> {
    return this.http.post<PedidoResponse>('/api/pedidos', request);
  }

  statusPedido(id: number): Observable<PedidoStatusResponse> {
    return this.http.get<PedidoStatusResponse>(`/api/pedidos/${id}`);
  }
}
