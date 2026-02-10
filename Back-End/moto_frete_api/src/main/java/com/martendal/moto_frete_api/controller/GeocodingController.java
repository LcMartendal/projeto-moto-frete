package com.martendal.moto_frete_api.controller;

import com.martendal.moto_frete_api.dto.rota.LocationDTO;
import com.martendal.moto_frete_api.service.rotas.GeocodingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/geocode")
@RequiredArgsConstructor
public class GeocodingController {

    private final GeocodingService service;

    @GetMapping
    public LocationDTO geocode(@RequestParam String endereco) {
        return service.getCoordenadas(endereco);
    }

}
