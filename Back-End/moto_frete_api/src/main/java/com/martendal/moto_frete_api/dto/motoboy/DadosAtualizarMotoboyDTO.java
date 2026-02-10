package com.martendal.moto_frete_api.dto.motoboy;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record DadosAtualizarMotoboyDTO(

        String nome,
        String nrTelefone,
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dtNascimento,
        String modeloVeiculo,
        String placaVeiculo,
        @Pattern(regexp = "\\d{4}", message = "Ano deve conter 4 dígitos")
        String anoVeiculo

) {
}
