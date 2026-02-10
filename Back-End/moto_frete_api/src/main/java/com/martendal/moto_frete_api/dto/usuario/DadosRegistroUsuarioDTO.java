package com.martendal.moto_frete_api.dto.usuario;

import com.martendal.moto_frete_api.dto.motoboy.DadosCadastroMotoboyDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosCadastroSolicitanteFreteDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record DadosRegistroUsuarioDTO (

        @Email @NotBlank String login,
        @NotBlank String senha,
        @NotBlank String role,
        @Valid DadosCadastroMotoboyDTO dadosMotoboy,
        @Valid DadosCadastroSolicitanteFreteDTO dadosSolicitanteFrete

) {}
