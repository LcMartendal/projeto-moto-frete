export interface DadosRequestCadastroSolicitanteFrete {
    id?: number;
    nome: string;
    cpfOuCnpj: string;
    nrTelefone: string;
    dtNascimento: string
}

export interface DadosRequestAtualizarSolicitanteFrete {
    nome: string;
    nrTelefone: string;
    dtNascimento: string
}

export interface DadosResponseSolicitanteFrete {
    id: number;
    nome: string;
    cpfOuCnpj: string;
    nrTelefone: string;
    dtNascimento: string
}