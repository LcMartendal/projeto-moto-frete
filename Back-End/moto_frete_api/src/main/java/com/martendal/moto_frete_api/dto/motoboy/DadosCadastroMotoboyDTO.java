package com.martendal.moto_frete_api.dto.motoboy;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.martendal.moto_frete_api.infra.annotation.cpfOuCnpj.CpfOuCnpjValido;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record DadosCadastroMotoboyDTO(

//        @NotNull
//        Long usuarioId,

        @NotBlank
        String nome,

        @NotBlank
        @CpfOuCnpjValido
        String cpf,

        @NotBlank
        String nrTelefone,

        @NotNull
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dtNascimento,

        @NotBlank
        String modeloVeiculo,

        @NotBlank
        String placaVeiculo,

        @Pattern(regexp = "\\d{4}", message = "Ano deve conter 4 dígitos")
        @NotBlank
        String anoVeiculo

) {
}
