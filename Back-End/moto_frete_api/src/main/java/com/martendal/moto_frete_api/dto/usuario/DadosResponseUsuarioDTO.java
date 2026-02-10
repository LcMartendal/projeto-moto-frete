package com.martendal.moto_frete_api.dto.usuario;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.martendal.moto_frete_api.dto.motoboy.DadosResponseMotoboyDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosResponseSolicitanteFreteDTO;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DadosResponseUsuarioDTO(

        Long id,
        String login,
        RoleUsuario role,
        DadosResponseMotoboyDTO dadosMotoboy,
        DadosResponseSolicitanteFreteDTO dadosSolicitanteFrete

) {}
