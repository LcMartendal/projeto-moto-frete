package com.martendal.moto_frete_api.dto.rota;

public record RotaResumoDTO(

        double distanciaKm,
        double duracaoMinutos,
        String polyline

) {}
