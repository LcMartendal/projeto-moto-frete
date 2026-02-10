package com.martendal.moto_frete_api.service.rotas.util;

import com.martendal.moto_frete_api.dto.rota.FreteRotaDTO;
import com.martendal.moto_frete_api.dto.rota.PontoRota;
import com.martendal.moto_frete_api.dto.rota.TipoPonto;
import com.martendal.moto_frete_api.entity.Motoboy;
import com.martendal.moto_frete_api.entity.frete.Frete;
import com.martendal.moto_frete_api.entity.frete.StatusFrete;
import com.martendal.moto_frete_api.repository.FreteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ObtedorEMapeadorDeRota {

    @Autowired
    private FreteRepository freteRepository;

    @Autowired
    private RotaOrdenacao rotaOrdenacao;

    public List<PontoRota> obterRotaMotoboy(Motoboy motoboy) {

        List<Frete> fretesAtivos =
                freteRepository.findByMotoboyAndStatus(
                        motoboy,
                        StatusFrete.ACEITO
                );

        List<FreteRotaDTO> fretesRota = fretesAtivos.stream()
                .map(this::mapearFrete)
                .toList();

        return rotaOrdenacao.ordenarGreedyColetaEntrega(
                new PontoRota(
                        null,
                        TipoPonto.POSICAO_MOTOBOY,
                        null,
                        motoboy.getLatitude(),
                        motoboy.getLongitude()),
                fretesRota);
    }


    private void recalcularRotaMotoboy(Motoboy motoboy) {

        List<PontoRota> rota = obterRotaMotoboy(motoboy);

        rota.forEach(p ->
                System.out.println(
                        p.tipo() + " | Frete " + p.Id()
                )
        );
    }


    private FreteRotaDTO mapearFrete(Frete frete) {

        Long id = frete.getId();

        return new FreteRotaDTO(
                id,
                new PontoRota(
                        id,
                        TipoPonto.ORIGEM_FRETE,
                        frete.getOrigemEndereco(),
                        frete.getOrigemLat(),
                        frete.getOrigemLng()
                ),
                new PontoRota(
                        id,
                        TipoPonto.DESTINO_FRETE,
                        frete.getDestinoEndereco(),
                        frete.getDestinoLat(),
                        frete.getDestinoLng()
                )
        );
    }
}
