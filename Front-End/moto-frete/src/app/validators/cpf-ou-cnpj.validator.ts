import { AbstractControl, ValidationErrors } from '@angular/forms';
import { validarCPF } from '../core/utils/cpf.util';
import { validarCNPJ } from '../core/utils/cnpj.util';

export function cpfOuCnpjValidator(control: AbstractControl): ValidationErrors | null {
  const rawValue = control.value || '';
  const value = rawValue.replace(/\D/g, ''); // remove tudo que não é número

  if (!value) return null; // vazio → ok, use Validators.required se necessário

  if (value.length === 11) {
    return validarCPF(value) ? null : { cpfOuCnpjInvalido: true };
  }

  if (value.length === 14) {
    return validarCNPJ(value) ? null : { cpfOuCnpjInvalido: true };
  }

  return { cpfOuCnpjInvalido: true }; // nem 11 nem 14 dígitos
}
