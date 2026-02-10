package com.martendal.moto_frete_api.controller;

import com.martendal.moto_frete_api.dto.ApiResponseDTO;
import com.martendal.moto_frete_api.dto.ApiResponseTokenDTO;
import com.martendal.moto_frete_api.dto.usuario.DadosLoginUsuarioDTO;
import com.martendal.moto_frete_api.dto.usuario.DadosRegistroUsuarioDTO;
import com.martendal.moto_frete_api.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AutenticacaoController {

    @Autowired
    private UsuarioService service;

    @PostMapping("/registro")
    public ResponseEntity registrar(@Valid @RequestBody DadosRegistroUsuarioDTO dados) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponseDTO<>(
                        "Usuário registrado com sucesso!",
                        service.register(dados)));
    }

    @PostMapping("/login")
    public ResponseEntity login(@Valid @RequestBody DadosLoginUsuarioDTO dados) {

        return ResponseEntity.status(HttpStatus.OK)
                .body(new ApiResponseTokenDTO<>(
                        "Login bem sucessedido!",
                        service.login(dados)));
    }
}
