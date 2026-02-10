package com.martendal.moto_frete_api.dto.solicitanteFrete;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DadosResponseSolicitanteFreteDTO(
        Long id,
        String nome,
        String cpfOuCnpj,
        String nrTelefone,
        LocalDate dtNascimento
) {
}

//        String email,
//        String role