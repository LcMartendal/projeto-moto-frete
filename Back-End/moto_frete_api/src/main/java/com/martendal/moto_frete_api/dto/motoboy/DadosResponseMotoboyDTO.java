package com.martendal.moto_frete_api.dto.motoboy;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DadosResponseMotoboyDTO(
        Long id,
        String nome,
        String cpf,
        String nrTelefone,
        LocalDate dtNascimento,
        String modeloVeiculo,
        String placaVeiculo,
        Integer anoVeiculo,
        DadosLocalizacaoMotoboyDTO localizacao

) {}
