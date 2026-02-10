package com.martendal.moto_frete_api.dto.solicitanteFrete;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public record DadosAtualizarSolicitanteFreteDTO(

        String nome,
        String nrTelefone,
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dtNascimento

) {
}
