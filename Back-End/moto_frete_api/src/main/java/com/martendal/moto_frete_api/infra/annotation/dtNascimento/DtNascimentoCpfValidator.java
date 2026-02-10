package com.martendal.moto_frete_api.infra.annotation.dtNascimento;

import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosCadastroSolicitanteFreteDTO;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class DtNascimentoCpfValidator implements ConstraintValidator<DtNascimentoObrigatorioParaCpf, DadosCadastroSolicitanteFreteDTO> {

    @Override
    public boolean isValid(
            DadosCadastroSolicitanteFreteDTO dto,
            ConstraintValidatorContext context) {

        if (dto == null) return true;

        String doc = dto.cpfOuCnpj();
        if (doc == null) return true;

        String numeros = doc.replaceAll("\\D", "");

        // CPF → dt_nascimento obrigatório
        if (numeros.length() == 11 && dto.dtNascimento() == null) {

            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            "dt_nascimento é obrigatória quando CPF é informado")
                    .addPropertyNode("dt_nascimento")
                    .addConstraintViolation();

            return false;
        }

        return true;
    }
}
