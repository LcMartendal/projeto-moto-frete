package com.martendal.moto_frete_api.dto.usuario;

import com.martendal.moto_frete_api.dto.motoboy.DadosAtualizarMotoboyDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosAtualizarSolicitanteFreteDTO;
import jakarta.validation.constraints.Email;

public record DadosAtualizarUsuarioDTO(

        @Email String login,
        String senha,
        DadosAtualizarMotoboyDTO dadosMotoboy,
        DadosAtualizarSolicitanteFreteDTO dadosSolicitanteFrete

) {
}
