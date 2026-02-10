package com.martendal.moto_frete_api.service.rotas;

import com.martendal.moto_frete_api.dto.rota.*;
import com.martendal.moto_frete_api.exception.rota.EnderecoNaoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class    RotaService {

    @Value(("${locationiq.api.key}"))
    private String locationIQ_API_KEY;

    @Value("${ors.api.key}")
    private String ors_API_KEY;

    private final RestTemplate restTemplate = new RestTemplate();

    //Usando LocationIQ
    public double[] gerarCoordenadas(String endereco) {
        String url = "https://us1.locationiq.com/v1/search.php?key=" +
                locationIQ_API_KEY + "&q=" + endereco.replace(" ", "+") + "&format=json";

        ResponseEntity<List<Map<String, Object>>> response =
                restTemplate.exchange(url, HttpMethod.GET, null,
                        new ParameterizedTypeReference<List<Map<String, Object>>>() {});

        if (response.getBody() == null || response.getBody().isEmpty()) {
            throw new EnderecoNaoEncontradoException("Endereço não encontrado: " + endereco);
        }

        Map<String, Object> first = response.getBody().get(0);

        double lon = Double.parseDouble((String) first.get("lon"));
        double lat = Double.parseDouble((String) first.get("lat"));

        return new double[]{lon, lat};
    }

    //Usando ORS
    public Map<String, Object> calcularRota(List<double[]> coordinates) {

        if (coordinates == null || coordinates.size() < 2) {
            throw new EnderecoNaoEncontradoException("Informe ao menos origem e destino");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(ors_API_KEY);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "coordinates", coordinates,
                "language", "pt",
                "instructions", true
        );

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(body, headers);

        try {
            return restTemplate.exchange(
                    "https://api.openrouteservice.org/v2/directions/driving-car",
                    HttpMethod.POST,
                    entity,
                    new ParameterizedTypeReference<Map<String, Object>>() {}
            ).getBody();
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            System.out.println("Erro ORS:");
            System.out.println(e.getResponseBodyAsString());
            throw new EnderecoNaoEncontradoException("Endereços origem ou destino não encontrado, tente ser mais específico");
        }
    }


}


