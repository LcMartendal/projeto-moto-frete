package com.martendal.moto_frete_api.dto.solicitanteFrete;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.martendal.moto_frete_api.infra.annotation.cpfOuCnpj.CpfOuCnpjValido;
import com.martendal.moto_frete_api.infra.annotation.dtNascimento.DtNascimentoObrigatorioParaCpf;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@DtNascimentoObrigatorioParaCpf
public record DadosCadastroSolicitanteFreteDTO(

//        @NotNull
//        Long usuarioId,

        @NotBlank
        String nome,

        @NotBlank
        @CpfOuCnpjValido
        String cpfOuCnpj,

        @NotBlank
        String nrTelefone,

        @NotNull
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dtNascimento

//        @NotBlank
//        String role

) {
}
