import { DadosRequestAtualizarMotoboy, DadosResponseMotoboy } from "./motoboy.model";
import { DadosRequestAtualizarSolicitanteFrete, DadosResponseSolicitanteFrete } from "./solicitante-frete.model";

export interface Usuario {
    id: number,
    login: string,
    role: RoleUsuario,
    dadosMotoboy: DadosResponseMotoboy,
    dadosSolicitanteFrete: DadosResponseSolicitanteFrete
}

export enum RoleUsuario {
    SOLICITANTE_FRETE = 'SOLICITANTE_FRETE',
    MOTOBOY = 'MOTOBOY'
}

export interface DadosRequestAtualizarUsuario {
    login?: string,
    senha?: string,
    dadosMotoboy?: DadosRequestAtualizarMotoboy,
    dadosSolicitanteFrete?: DadosRequestAtualizarSolicitanteFrete
}