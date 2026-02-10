ALTER TABLE frete
ADD COLUMN criador INTEGER;

ALTER TABLE frete
ADD CONSTRAINT frete_criador_fkey
FOREIGN KEY (criador)
REFERENCES solicitante_frete(id)
ON DELETE CASCADE;