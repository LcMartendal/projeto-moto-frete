import { DadosResponseMotoboy } from './usuario/motoboy.model';
import { DadosResponseSolicitanteFrete } from './usuario/solicitante-frete.model';
import { RoleUsuario } from './usuario/update.model';

export interface ApiResponse<T> {
  message: string;
  data: T;
}

export interface ApiResponseToken<T> {
  message: string;
  token: T;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export interface InformacoesUsuarioLogado {
  id: number;
  login: string;
  role: RoleUsuario;
  dadosSolicitanteFrete?: DadosResponseSolicitanteFrete | null;
  dadosMotoboy?: DadosResponseMotoboy | null;
}
