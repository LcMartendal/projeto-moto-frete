CREATE TABLE IF NOT EXISTS solicitante_frete (

    id SERIAL PRIMARY KEY,
    usuario_id INTEGER NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    nome VARCHAR(150),
    cpf_ou_cnpj VARCHAR(14) NOT NULL CHECK (
        (length(cpf_ou_cnpj) = 11 AND dt_nascimento IS NOT NULL)
        OR
        (length(cpf_ou_cnpj) = 14)
    ),
    dt_nascimento DATE,
    criado_em TIMESTAMP DEFAULT NOW()

);