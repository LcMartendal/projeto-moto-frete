export interface DadosRequestCadastroMotoboy {
    id?: number;
    nome: string;
    cpf: string;
    nrTelefone: string;
    dtNascimento: string;
    modeloVeiculo: string;
    placaVeiculo: string;
    anoVeiculo: string;
}

export interface DadosRequestAtualizarMotoboy {
    nome: string;
    nrTelefone: string;
    dtNascimento: string;
    modeloVeiculo: string;
    placaVeiculo: string;
    anoVeiculo: string;
}

export interface DadosResponseMotoboy {
    id?:number
    nome?: string,
    cpf?: string,
    nrTelefone?: string,
    dtNascimento?: Date,
    modeloVeiculo?: string,
    placaVeiculo?: string,
    anoVeiculo?: number,
    localizacao?: DadosResponseLocalizacaoMotoboy
}

export interface DadosResponseLocalizacaoMotoboy {
    id?: number,
    nome?: string,
    latitude?: number,
    longitude?: number
}

export interface DadosLocalizacaoMotoboy {
    latitude: number, longitude: number
}