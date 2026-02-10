package com.martendal.moto_frete_api.entity;

import com.martendal.moto_frete_api.dto.motoboy.DadosCadastroMotoboyDTO;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "motoboy")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Motoboy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne @JoinColumn(name="usuario_id", nullable=false)
    private Usuario usuario;

    private Double latitude;

    private Double longitude;

    private String nome;

    private String cpf;

    @Column(name = "nr_telefone")
    private String nrTelefone;

    @Column(name = "dt_nascimento")
    private LocalDate dtNascimento;

    @Column(name = "modelo_veiculo")
    private String modeloVeiculo;

    @Column(name = "placa_veiculo")
    private String placaVeiculo;

    @Column(name = "ano_veiculo")
    private int anoVeiculo;

    @JoinColumn(name = "criado_em")
    private LocalDateTime criadoEm = LocalDateTime.now();

    public Motoboy(DadosCadastroMotoboyDTO dados, Usuario usuario) {
        this.usuario = usuario;
        this.nome = dados.nome();
        this.cpf = dados.cpf();
        this.nrTelefone = dados.nrTelefone();
        this.dtNascimento = dados.dtNascimento();
        this.modeloVeiculo = dados.modeloVeiculo();
        this.placaVeiculo = dados.placaVeiculo();
        this.anoVeiculo = Integer.parseInt(dados.anoVeiculo());
    }
}
