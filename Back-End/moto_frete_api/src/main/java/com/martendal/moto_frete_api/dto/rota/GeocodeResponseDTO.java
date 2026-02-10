package com.martendal.moto_frete_api.dto.rota;

import java.util.List;

public record GeocodeResponseDTO(List<ResultDTO> results, String status) {}
