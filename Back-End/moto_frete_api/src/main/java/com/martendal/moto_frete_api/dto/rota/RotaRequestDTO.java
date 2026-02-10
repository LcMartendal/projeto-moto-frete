package com.martendal.moto_frete_api.dto.rota;

import java.util.List;

public record RotaRequestDTO(

        String origem,
        List<String> paradas,
        String destino

){}

