package com.martendal.moto_frete_api.service.rotas;

import com.martendal.moto_frete_api.dto.rota.GeocodeResponseDTO;
import com.martendal.moto_frete_api.dto.rota.LocationDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeocodingService {

    private static final String API_KEY = "";
    private static final String URL =
            "https://maps.googleapis.com/maps/api/geocode/json?address={address}&key={key}";

    private final RestTemplate restTemplate = new RestTemplate();

    public LocationDTO getCoordenadas(String endereco) {

        GeocodeResponseDTO response = restTemplate.getForObject(
                URL,
                GeocodeResponseDTO.class,
                endereco,
                API_KEY
        );

        if (response == null ||
                response.results().isEmpty()) {
            throw new RuntimeException("Endereço não encontrado");
        }

        return response
                .results()
                .get(0)
                .geometry()
                .location();
    }
}
