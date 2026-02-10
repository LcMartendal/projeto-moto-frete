import { DadosRequestAtualizarMotoboy } from "./motoboy.model";
import { DadosRequestAtualizarSolicitanteFrete } from "./solicitante-frete.model";

export interface AtualizarUsuarioRequest {
    login: string;
    senha: string;
    role: RoleUsuario;
    dadosMotoboy?: DadosRequestAtualizarMotoboy | null,
    dadosSolicitanteFrete?: DadosRequestAtualizarSolicitanteFrete | null
}

export enum RoleUsuario {
    SOLICITANTE_FRETE = 'SOLICITANTE_FRETE',
    MOTOBOY = 'MOTOBOY'
}