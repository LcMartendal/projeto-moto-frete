package com.martendal.moto_frete_api.controller;

import com.martendal.moto_frete_api.dto.ApiResponseDTO;
import com.martendal.moto_frete_api.dto.motoboy.*;
import com.martendal.moto_frete_api.service.MotoboyService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/motoboys")
public class MotoboyController {

    @Autowired
    private MotoboyService service;



    @PutMapping("/localizacao/{id}")
    public ResponseEntity atualizarLocalizacao(
            @PathVariable Long id,
            @Valid @RequestBody DadosAtualizarLocalizacaoMotoboyDTO dados
    ) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>(
                        "Localização do motoboy atualizada com sucesso!",
                        service.updateLocation(id, dados)));
    }

    @GetMapping("/relatorio/{id}")
    public ResponseEntity relatorio (@PathVariable Long id) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>(
                        "Localização do motoboy atualizada com sucesso!",
                        service.generateMotoboyMonthlyReport(id)));
    }

}
