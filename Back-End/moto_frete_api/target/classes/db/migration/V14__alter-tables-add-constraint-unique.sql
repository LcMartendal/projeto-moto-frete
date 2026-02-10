ALTER TABLE motoboy
ADD CONSTRAINT uk_motoboy_usuario UNIQUE (usuario_id);

ALTER TABLE solicitante_frete
ADD CONSTRAINT uk_solicitante_usuario UNIQUE (usuario_id);
