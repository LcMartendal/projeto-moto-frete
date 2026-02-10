package com.martendal.moto_frete_api.dto.motoboy;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DadosResponseRelatorioFreteMotoboyDTO(
        int totalCorridas,
        double ganhos,
        double kmsPercorridos
) {}
