package com.martendal.moto_frete_api.service.rotas.util;

import com.martendal.moto_frete_api.dto.rota.RotaResumoDTO;
import com.martendal.moto_frete_api.exception.rota.EnderecoNaoEncontradoException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class ExtraidorResumoRota {

    public RotaResumoDTO extrairResumoRota(Map<String, Object> rotaORS) {

        if (rotaORS == null || !rotaORS.containsKey("routes")) {
            return null;
        }

        List<Map<String, Object>> routes =
                (List<Map<String, Object>>) rotaORS.get("routes");

        if (routes.isEmpty()) {
            return null;
        }

        Map<String, Object> route = routes.get(0);

        Map<String, Object> summary =
                (Map<String, Object>) route.get("summary");

        if (summary.isEmpty()) {
            throw new EnderecoNaoEncontradoException("Endereço da origem ou destino inválidos, tente por mais informações");
        }

        double distanciaMetros =
                ((Number) summary.get("distance")).doubleValue();

        double duracaoSegundos =
                ((Number) summary.get("duration")).doubleValue();

        String polyline = (String) route.get("geometry");

        return new RotaResumoDTO(
                distanciaMetros / 1000.0, // km
                duracaoSegundos / 60.0,   // minutos
                polyline
        );
    }

}
