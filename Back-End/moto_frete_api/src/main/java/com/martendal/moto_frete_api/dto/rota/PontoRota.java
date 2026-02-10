package com.martendal.moto_frete_api.dto.rota;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record PontoRota(

        Long Id,
        TipoPonto tipo,
        String endereco,
        double latitude,
        double longitude

) {}
