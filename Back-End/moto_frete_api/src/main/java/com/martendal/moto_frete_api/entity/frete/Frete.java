package com.martendal.moto_frete_api.entity.frete;

import com.martendal.moto_frete_api.entity.Motoboy;
import com.martendal.moto_frete_api.entity.SolicitanteFrete;
import com.martendal.moto_frete_api.dto.frete.DadosInserirFreteDTO;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "frete")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Frete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne @JoinColumn(name = "criador_id")
    private SolicitanteFrete criador;

    @ManyToOne @JoinColumn(name = "motoboy_id")
    private Motoboy motoboy;

    private String origemEndereco;
    private Double origemLat;
    private Double origemLng;

    private String destinoEndereco;
    private Double destinoLat;
    private Double destinoLng;

    private Double distanciaKm;

    private Double valor;

    @JoinColumn(name = "descricao")
    private String descricao;

    @JoinColumn(name = "dt_conclusao")
    private LocalDate dtConclusao;

    @Enumerated(EnumType.STRING)
    private StatusFrete status;

    private LocalDateTime createdAt = LocalDateTime.now();

    public Frete(DadosInserirFreteDTO dados,
                 StatusFrete status,
                 SolicitanteFrete criador
    ) {
        this.criador = criador;
        this.origemEndereco = dados.origem();
        this.destinoEndereco = dados.destino();
        this.status = status;
    }

    public Frete(DadosInserirFreteDTO dados,
                 StatusFrete status,
                 SolicitanteFrete criador,
                 Double origemLat,
                 Double origemLng,
                 Double destinoLat,
                 Double destinoLng
    ) {

        this.criador = criador;
        this.origemEndereco = dados.origem();
        this.destinoEndereco = dados.destino();
        this.status = status;
        this.origemLat = origemLat;
        this.origemLng = origemLng;
        this.destinoLat = destinoLat;
        this.destinoLng = destinoLng;
    }
}
