import { CommonModule } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators, FormsModule } from '@angular/forms';
import { AuthService } from '../../core/services/autenticacao-service/auth.service';
import { cpfOuCnpjValidator } from '../../validators/cpf-ou-cnpj.validator';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatDatepickerModule } from '@angular/material/datepicker';
import { MatNativeDateModule } from '@angular/material/core';
import { Router, RouterModule } from '@angular/router';
import { RoleUsuario } from '../../core/models/usuario/update.model';
import { DadosRequestCadastroUsuario } from '../../core/models/usuario/auth.model';

@Component({
  selector: 'app-cadastro',
  standalone: true,
  imports:
    [
      CommonModule,
      FormsModule,
      ReactiveFormsModule,
      MatFormFieldModule,
      MatInputModule,
      MatButtonModule,
      MatSelectModule,
      MatIconModule,
      MatNativeDateModule,
      MatDatepickerModule,
      RouterModule
    ],
  templateUrl: './cadastro.component.html',
  styleUrls: ['./cadastro.component.scss'],
})
export class CadastroComponent implements OnInit {

  private fb = inject(FormBuilder);
  private authService = inject(AuthService);
  private router = inject(Router);

  formCadastro = this.fb.group({
    login: ['', [Validators.required, Validators.email]],
    senha: ['', Validators.required],
    role: ['', Validators.required],
    nome: ['', Validators.required],
    nrTelefone: ['', Validators.required],
    cpf: [''],
    cpfOuCnpj: [''],
    dtNascimento: [null],
    modeloVeiculo: [''],
    placaVeiculo: [''],
    anoVeiculo: [''],
  });

  ngOnInit() {
    this.formCadastro.get('role')?.valueChanges.subscribe((role) => {
      this.atualizarValidadores(role);
    });
  }

  cadastrar() {
    if (this.formCadastro.invalid) { return; }

    let dadosUsuario!: DadosRequestCadastroUsuario;
    const dtNascimento: Date = this.formCadastro.get('dtNascimento')!.value!;

    if (this.formCadastro.get('role')?.value === RoleUsuario.MOTOBOY) {
      dadosUsuario = {
        login: this.formCadastro.value.login as string,
        senha: this.formCadastro.value.senha as string,
        role: this.formCadastro.value.role as RoleUsuario,
        dadosMotoboy: {
          nome: this.formCadastro.value.nome as string,
          cpf: this.formCadastro.value.cpf as string,
          nrTelefone: this.formCadastro.value.nrTelefone as string,
          dtNascimento: dtNascimento?.toISOString().substring(0, 10) ,
          modeloVeiculo: this.formCadastro.value.modeloVeiculo as string,
          placaVeiculo: this.formCadastro.value.placaVeiculo as string,
          anoVeiculo: this.formCadastro.value.anoVeiculo as string
        }
      }
    } else if (this.formCadastro.get('role')?.value === RoleUsuario.SOLICITANTE_FRETE) {
      dadosUsuario = {
        login: this.formCadastro.value.login as string,
        senha: this.formCadastro.value.senha as string,
        role: this.formCadastro.value.role as RoleUsuario,
        dadosSolicitanteFrete: {
          nome: this.formCadastro.value.nome as string,
          cpfOuCnpj: this.formCadastro.value.cpfOuCnpj as string,
          nrTelefone: this.formCadastro.value.nrTelefone as string,
          dtNascimento: dtNascimento?.toISOString().substring(0, 10)
        }
      }

      console.log("Cadastro bem sucedido");
    }
    this.authService.register(dadosUsuario).subscribe({
      next: (res) => {
        console.log(res)
        this.router.navigate(['/home'])
      }, error: (err) => {
        console.log(err)
      }
    })

  }

  private atualizarValidadores(role: string | null) {
    const cpf = this.formCadastro.get('cpf');
    const cpfOuCnpj = this.formCadastro.get('cpfOuCnpj');
    const dtNascimento = this.formCadastro.get('dtNascimento');
    const modeloVeiculo = this.formCadastro.get('modeloVeiculo');
    const placaVeiculo = this.formCadastro.get('placaVeiculo');
    const anoVeiculo = this.formCadastro.get('anoVeiculo');

    [cpf, cpfOuCnpj, dtNascimento, modeloVeiculo, placaVeiculo, anoVeiculo].forEach((c) => {
      c?.clearValidators();
    });

    if (role === RoleUsuario.MOTOBOY) {
      cpf?.setValidators([Validators.required, cpfOuCnpjValidator]);
      dtNascimento?.setValidators(Validators.required);
      modeloVeiculo?.setValidators(Validators.required);
      placaVeiculo?.setValidators(Validators.required);
      anoVeiculo?.setValidators([Validators.required, Validators.min(2000)]);
    }

    if (role === RoleUsuario.SOLICITANTE_FRETE) {
      cpfOuCnpj?.setValidators([Validators.required, cpfOuCnpjValidator]);
      dtNascimento?.setValidators(Validators.required);
    }

    [cpf, cpfOuCnpj, dtNascimento, modeloVeiculo, placaVeiculo, anoVeiculo].forEach((c) =>
      c?.updateValueAndValidity()
    );
  }
}
