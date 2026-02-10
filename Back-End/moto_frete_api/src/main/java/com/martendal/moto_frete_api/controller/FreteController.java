package com.martendal.moto_frete_api.controller;

import com.martendal.moto_frete_api.dto.ApiResponseDTO;
import com.martendal.moto_frete_api.dto.frete.DadosInserirFreteDTO;
import com.martendal.moto_frete_api.dto.frete.DadosResponseFreteDTO;
import com.martendal.moto_frete_api.dto.motoboy.DadosAtualizarLocalizacaoMotoboyDTO;
import com.martendal.moto_frete_api.dto.motoboy.DadosLocalizacaoMotoboyDTO;
import com.martendal.moto_frete_api.entity.frete.StatusFrete;
import com.martendal.moto_frete_api.service.FreteService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/fretes")
public class FreteController {

    @Autowired
    private FreteService service;

    @PostMapping("/inserir")
    public ResponseEntity inserir(@Valid @RequestBody DadosInserirFreteDTO dados) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseDTO<>("Frete inserido com sucesso!", service.insert(dados)));
    }

    @GetMapping("/pendentes/{idMotoboy}")
    public ResponseEntity<ApiResponseDTO<Page<DadosResponseFreteDTO>>> listarPendentes(
            @PathVariable Long idMotoboy,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);

        Page<DadosResponseFreteDTO> fretes =
                service.findAllPending(pageable, idMotoboy);

        return ResponseEntity.ok(
                new ApiResponseDTO<>("Listagem de fretes pendentes bem sucedida", fretes)
        );
    }

    @GetMapping("/{statusFrete}/{usuarioId}")
    public ResponseEntity listarPorStatusFreteEUsuarioId(
            @PathVariable StatusFrete statusFrete,
            @PathVariable Long usuarioId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        Pageable pageable = PageRequest.of(page, size);
        Page<DadosResponseFreteDTO> fretes = service.findAllByStatusAndUserId(pageable, statusFrete, usuarioId);

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>("Listagem de fretes pendentes bem sucessedida", fretes));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity excluir(@PathVariable Long id) {

        service.delete(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>("Frete deletado com sucesso!", null));
    }

    @PutMapping("/{frete_id}/aceitar/{motoboy_id}")
    public ResponseEntity aceitar(
            @PathVariable Long frete_id,
            @PathVariable Long motoboy_id
    ) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>(
                        "Frete aceito com sucesso",
                        service.accept(frete_id, motoboy_id)));
    }

    @PutMapping("/concluir/{id}")
    public ResponseEntity concluir(@PathVariable Long id) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>("Frete concluido com sucesso", service.conclude(id)));
    }

    @GetMapping("/rota/{motoboy_id}")
    public ResponseEntity mostrarRota(@PathVariable Long motoboy_id) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>("rota", service.getRota(motoboy_id)));
    }

}
