export interface Frete {
  id: number;
  nomeDoSolicitante: string;
  origem: string;
  destino: string;
  distanciaKm?: number;
  valor?: number;
  status: StatusFrete;
}

export enum StatusFrete {
  PENDENTE = 'PENDENTE',
  ACEITO = 'ACEITO',
  CONCLUIDO = 'CONCLUIDO',
}

export interface DadosRequestFrete {
  criadorId: number;
  origem: string;
  destino: string;
}

export interface DadosResponseFrete {
  id: number;
  nomeDoSolicitante: string;
  origem: string;
  destino: string;
  distanciaKm?: number;
  valor?: number;
  status: StatusFrete;
}

export interface PontoRota {
  id: number;
  tipo: TipoPonto;
  endereco: string;
  latitude: number;
  longitude: number;
}

export enum TipoPonto {
  ORIGEM_FRETE = 'ORIGEM_FRETE',
  DESTINO_FRETE = 'DESTINO_FRETE',
  POSICAO_MOTOBOY = 'POSICAO_MOTOBOY'
}
