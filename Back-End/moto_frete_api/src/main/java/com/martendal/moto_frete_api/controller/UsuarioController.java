package com.martendal.moto_frete_api.controller;

import com.martendal.moto_frete_api.dto.ApiResponseDTO;
import com.martendal.moto_frete_api.dto.usuario.*;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService service;

    @PutMapping("/{id}")
    public ResponseEntity atualizar(
            @PathVariable Long id,
            @Valid @RequestBody DadosAtualizarUsuarioDTO dados
    ) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>(
                        "Usuário atualizado com sucesso!",
                        service.update(id, dados)));
    }

    @GetMapping("/me")
    public ResponseEntity me(@AuthenticationPrincipal Usuario usuario) {
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>(
                        "Usuário listado com sucesso!",
                        service.getAuthenticatedUser(usuario)));
    }

    @GetMapping("/{login}")
    public ResponseEntity procurarPorLogin(@PathVariable String login) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>(
                        "Usuário listado com sucesso!",
                        service.findByLogin(login)));
    }

    @GetMapping
    public ResponseEntity listarUsuarios(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<DadosResponseUsuarioDTO> usuarios = service.findAll(pageable);

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>(
                        "Usuários listados com sucesso!",
                        usuarios));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deletar(@PathVariable Long id) {

        service.delete(id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseDTO<>(
                        "Usuário deletado com sucesso!",
                        null));
    }

}
