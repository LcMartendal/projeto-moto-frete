package com.martendal.moto_frete_api.dto.frete;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DadosInserirFreteDTO(
        @NotNull Long criadorId,
        @NotBlank String origem,
        @NotBlank String destino,
        @NotBlank String descricao
) {}
