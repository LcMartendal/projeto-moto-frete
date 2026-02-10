import { Component, inject, OnInit } from '@angular/core';
// Angular Material
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { CommonModule } from '@angular/common';
import {
  FormBuilder,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { UsuarioService } from '../../core/services/usuario-service/usuario.service';
import { DadosRequestAtualizarUsuario, Usuario } from '../../core/models/usuario/usuario.model';
import {
  ApiResponse,
  InformacoesUsuarioLogado,
} from '../../core/models/api-response.model';
import { RoleUsuario } from '../../core/models/usuario/update.model';

@Component({
  selector: 'app-perfil-usuario',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatButtonModule,
    MatSelectModule,
    MatIconModule,
  ],
  templateUrl: './perfil-usuario.component.html',
  styleUrl: './perfil-usuario.component.scss',
})
export class PerfilUsuarioComponent implements OnInit {
  private usuarioService = inject(UsuarioService);
  private fb = inject(FormBuilder);
  edicaoAtivada = false;

  ngOnInit(): void {
    this.usuarioService.usuarioLogado().subscribe({
      next: (usuario) => {
        this.formEditar.patchValue({
          login: usuario.data.login,
          role: usuario.data.role,
        });

        switch (usuario.data.role) {
          case 'SOLICITANTE_FRETE':
            this.preencherSolicitanteFrete(usuario);
            break;

          case 'MOTOBOY':
            this.preencherMotoboy(usuario);
            break;

          default:
            console.warn('Role sem formulário específico:', usuario.data.role);
        }
      },
      error: (err) => {
        console.error('Erro ao obter o usuário logado:', err);
      },
    });
  }

  formEditar = this.fb.group({
    login: [
      { value: '', disabled: true },
      [Validators.required, Validators.email],
    ],
    senha: [{ value: '', disabled: true }, Validators.required],
    role: [{ value: '', disabled: true }, Validators.required],
    nome: [{ value: '', disabled: true }, Validators.required],
    nrTelefone: [{ value: '', disabled: true }, Validators.required],
    cpf: [{ value: '', disabled: true }],
    cpfOuCnpj: [{ value: '', disabled: true }],
    dtNascimento: [{ value: '', disabled: true }],
    modeloVeiculo: [{ value: '', disabled: true }],
    placaVeiculo: [{ value: '', disabled: true }],
    anoVeiculo: [{ value: null as number | null, disabled: true }],
  });

  atualizar(): void {
    if (this.formEditar.invalid) {
      this.formEditar.markAllAsTouched();
      return;
    }

    const dadosAtualizados = this.retornarValoresHabilitados();

    this.usuarioService.atualizarUsuario(dadosAtualizados).subscribe({
      next: () => {
        console.log('Usuário atualizado com sucesso');
        this.edicaoAtivada = false;
        this.formEditar.disable();
      },
      error: (err) => console.error('Erro ao atualizar usuário', err),
    });
  }

  deletarConta() { 
    this.usuarioService.deletarUsuario().subscribe({
      next: (res) => {
        alert("Usuário deletado com sucesso!")
        window.location.href = '/home';
      }
    })
  }


  clickNoBotaoEditar(): void {
    this.edicaoAtivada = true;

    this.formEditar.get('login')?.enable();
    this.formEditar.get('nome')?.enable();
    this.formEditar.get('nome')?.enable();
    this.formEditar.get('nrTelefone')?.enable();
    this.formEditar.get('dtNascimento')?.enable();

    const role = this.formEditar.get('role')?.value;

    if (role === 'MOTOBOY') {
      this.formEditar.get('modeloVeiculo')?.enable();
      this.formEditar.get('placaVeiculo')?.enable();
      this.formEditar.get('anoVeiculo')?.enable();
    }
  }

  private preencherSolicitanteFrete(
    usuario: ApiResponse<InformacoesUsuarioLogado>
  ): void {
    const solicitante = usuario.data.dadosSolicitanteFrete;

    if (!solicitante) {
      console.warn('Dados de solicitante não encontrados');
      return;
    }

    this.formEditar.patchValue({
      nome: solicitante.nome,
      cpfOuCnpj: solicitante.cpfOuCnpj,
      dtNascimento: solicitante.dtNascimento,
      nrTelefone: solicitante.nrTelefone,
    });
  }

  private preencherMotoboy(
    usuario: ApiResponse<InformacoesUsuarioLogado>
  ): void {
    const motoboy = usuario.data.dadosMotoboy;

    if (!motoboy) {
      console.warn('Dados de motoboy não encontrados');
      return;
    }

    this.formEditar.patchValue({
      nome: motoboy.nome,
      nrTelefone: motoboy.nrTelefone,
      cpf: motoboy.cpf,
      modeloVeiculo: motoboy.modeloVeiculo,
      placaVeiculo: motoboy.placaVeiculo,
      anoVeiculo: motoboy.anoVeiculo,
    });
  }

  private retornarValoresHabilitados(): DadosRequestAtualizarUsuario {
    const form = this.formEditar;
    const result: DadosRequestAtualizarUsuario = {};

    ['login', 'senha'].forEach(key => {
      const control = form.get(key);
      if (control?.enabled) {
        const typedKey = key as keyof DadosRequestAtualizarUsuario;
        result[typedKey] = control.value;
      }
    });

    const motoboyKeys = ['nome', 'nrTelefone', 'cpf', 'modeloVeiculo', 'placaVeiculo', 'anoVeiculo'];
    const motoboyValues = motoboyKeys.reduce((acc, key) => {
      const control = form.get(key);
      if (control?.enabled) acc[key] = control.value;
      return acc;
    }, {} as any);

    if (Object.keys(motoboyValues).length) result.dadosMotoboy = motoboyValues;

    const solicitanteKeys = ['nome', 'nrTelefone', 'dtNascimento', 'cpfOuCnpj'];
    const solicitanteValues = solicitanteKeys.reduce((acc, key) => {
      const control = form.get(key);
      if (control?.enabled) acc[key] = control.value;
      return acc;
    }, {} as any);

    if (Object.keys(solicitanteValues).length) result.dadosSolicitanteFrete = solicitanteValues;

    return result;
  }

}
