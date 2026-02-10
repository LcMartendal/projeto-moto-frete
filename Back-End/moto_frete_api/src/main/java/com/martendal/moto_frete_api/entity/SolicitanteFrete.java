package com.martendal.moto_frete_api.entity;

import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosCadastroSolicitanteFreteDTO;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitante_frete")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SolicitanteFrete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    private String nome;

    private String cpfOuCnpj;

    @JoinColumn(name = "nr_telefone")
    private String nrTelefone;

    @JoinColumn(name = "dt_nascimento")
    private LocalDate dtNascimento;

    @JoinColumn(name = "criado_em")
    private LocalDateTime criadoEm = LocalDateTime.now();

    public SolicitanteFrete(Usuario usuario, DadosCadastroSolicitanteFreteDTO dados) {
        this.usuario = usuario;
        this.nome = dados.nome();
        this.cpfOuCnpj = dados.cpfOuCnpj();
        this.nrTelefone = dados.nrTelefone();
        this.dtNascimento = dados.dtNascimento();
    }
}