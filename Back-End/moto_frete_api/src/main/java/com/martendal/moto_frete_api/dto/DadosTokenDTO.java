package com.martendal.moto_frete_api.dto;

import com.martendal.moto_frete_api.dto.motoboy.DadosResponseMotoboyDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosResponseSolicitanteFreteDTO;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;

public record DadosTokenDTO(
        Long userId,
        String login,
        RoleUsuario role,
        DadosResponseMotoboyDTO motoboy,
        DadosResponseSolicitanteFreteDTO solicitanteFrete
) {}
