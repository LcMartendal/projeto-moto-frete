import { DadosRequestCadastroMotoboy } from './motoboy.model';
import { DadosRequestCadastroSolicitanteFrete } from './solicitante-frete.model';
import { RoleUsuario } from './usuario.model';

export interface AuthUser {
  userId: number;
  role: RoleUsuario;
  motoboyId?: number;
  solicitanteId?: number;
}

export interface LoginRequest {
  login: string;
  senha: string;
}

export interface LoginResponse {
  token: string;
}

export interface DadosRequestCadastroUsuario {
  login: string;
  senha: string;
  role: RoleUsuario;
  dadosMotoboy?: DadosRequestCadastroMotoboy | null;
  dadosSolicitanteFrete?: DadosRequestCadastroSolicitanteFrete | null;
}

export interface DadosResponseCadastroUsuario {
  id: number;
  login: string;
  role: string;
}
