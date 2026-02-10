package com.martendal.moto_frete_api.dto.frete;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.martendal.moto_frete_api.entity.frete.StatusFrete;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DadosResponseFreteDTO(

        Long id,
        String nomeDoSolicitante, //Arrumar posteriormente
        String nomeMotoboy,
        String origem,
        String destino,
        Double distanciaKm,
        Double valor,
        String descricao,
        LocalDate dtConclusao,
        StatusFrete status
) {}
