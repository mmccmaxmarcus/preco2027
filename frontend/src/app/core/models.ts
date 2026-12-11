export interface ItemForm {
  descricao: string;
  custo: number | null;
  precoAtual: number | null;
}

export interface ItemRequest {
  descricao: string;
  custo: number;
  precoAtual: number;
}

export interface SimulacaoRequest {
  regime: string;
  versaoRegra: string | null;
  aliquotaPersonalizada: number | null;
  margemDesejada: number;
  itens: ItemRequest[];
}

export interface ResultadoItem {
  descricao: string;
  custo: number;
  precoAtual: number;
  liquidoAtual: number;
  margemAtualPercentual: number;
  liquidoDesejado: number;
  precoSugerido: number;
  creditoComprador: number;
  variacaoPercentual: number;
  precoEquivalentePorDentro: number;
}

export interface SimulacaoResponse {
  regime: string;
  versaoRegra: string;
  aliquotaTotal: number;
  observacaoRegra: string;
  margemDesejada: number;
  itens: ResultadoItem[];
}

export interface Regra {
  versao: string;
  inicioVigencia: string;
  aliquotaCbs: number;
  aliquotaIbs: number;
  observacao: string;
}

export interface LeadRequest {
  nome: string;
  email: string;
  cnpj: string;
  empresa: string | null;
}

export interface SimulacaoEnvio {
  regime: string;
  versaoRegra: string | null;
  aliquotaPersonalizada: number | null;
  margemDesejada: number;
  itens: ItemRequest[];
}

export interface PedidoRequest {
  email: string;
  cnpj: string;
  simulacao?: SimulacaoEnvio;
}

export interface PedidoResponse {
  id: number;
  valor: number;
  checkoutUrl?: string;
  mensagem: string;
}

export interface PedidoStatusResponse {
  id: number;
  status: 'PENDENTE' | 'PAGO' | 'ENTREGUE' | 'CANCELADO';
  valor: number;
  pago: boolean;
  downloadUrl?: string;
}
