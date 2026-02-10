package com.martendal.moto_frete_api.service.rotas.util;

import com.martendal.moto_frete_api.dto.rota.FreteRotaDTO;
import com.martendal.moto_frete_api.dto.rota.PontoRota;
import com.martendal.moto_frete_api.dto.rota.TipoPonto;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class RotaOrdenacao {

    public List<PontoRota> ordenarGreedy(
            PontoRota inicio,
            List<FreteRotaDTO> fretes
    ) {

        List<PontoRota> rota = new ArrayList<>();
        List<PontoRota> pendentes = new ArrayList<>();
        Set<Long> fretesColetados = new HashSet<>();

        PontoRota atual = inicio;

        rota.add(inicio);

        for (FreteRotaDTO f : fretes) {
            pendentes.add(f.origem());
            pendentes.add(f.destino());
        }

        while (!pendentes.isEmpty()) {

            final PontoRota atualFinal = atual;

            Optional<PontoRota> optProximo = pendentes.stream()
                    .filter(p ->
                            p.tipo() == TipoPonto.ORIGEM_FRETE ||
                                    fretesColetados.contains(p.Id())
                    )
                    .min(Comparator.comparingDouble(p ->
                            CalculadoraDistancia.distancia(atualFinal, p)
                    ));

            if (optProximo.isEmpty()) {
                throw new IllegalStateException(
                        "Nenhum próximo ponto válido encontrado. Pendentes: " + pendentes
                );
            }

            PontoRota proximo = optProximo.get();

            rota.add(proximo);
            pendentes.remove(proximo);

            if (proximo.tipo() == TipoPonto.ORIGEM_FRETE) {
                fretesColetados.add(proximo.Id());
            }

            atual = proximo;
        }

        return rota;
    }

    public List<PontoRota> ordenarGreedyColetaEntrega(
            PontoRota inicio,
            List<FreteRotaDTO> fretes
    ) {

        List<PontoRota> rota = new ArrayList<>();
        List<PontoRota> pendentes = new ArrayList<>();
        Set<Long> fretesColetados = new HashSet<>();

        PontoRota atual = inicio;
        rota.add(inicio);

        for (FreteRotaDTO f : fretes) {
            pendentes.add(f.origem());
            pendentes.add(f.destino());
        }

        while (!pendentes.isEmpty()) {

            final PontoRota atualFinal = atual;

            List<PontoRota> candidatos = pendentes.stream()
                    .filter(p -> pontoValido02(p, fretesColetados))
                    .toList();

            if (candidatos.isEmpty()) {
                throw new IllegalStateException(
                        "Nenhum ponto válido. Pendentes: " + pendentes
                );
            }

            List<PontoRota> destinosDisponiveis = candidatos.stream()
                    .filter(p -> p.tipo() == TipoPonto.DESTINO_FRETE)
                    .toList();

            List<PontoRota> considerados =
                    !destinosDisponiveis.isEmpty()
                            ? destinosDisponiveis
                            : candidatos;

            PontoRota proximo = considerados.stream()
                    .min(Comparator.comparingDouble(p ->
                            CalculadoraDistancia.distancia(atualFinal, p)
                    ))
                    .orElseThrow();

            rota.add(proximo);
            pendentes.remove(proximo);

            if (proximo.tipo() == TipoPonto.ORIGEM_FRETE) {
                fretesColetados.add(proximo.Id());
            }

            atual = proximo;
        }


        return rota;
    }

    private boolean pontoValido02(
            PontoRota candidato,
            Set<Long> fretesColetados
    ) {

        if (candidato.tipo() == TipoPonto.ORIGEM_FRETE) {
            return true;
        }

        return fretesColetados.contains(candidato.Id());
    }


    private boolean pontoValido(
            PontoRota candidato,
            PontoRota atual,
            Set<Long> fretesColetados
    ) {

        if (candidato.tipo() == TipoPonto.ORIGEM_FRETE) {
            return true;
        }

        if (!fretesColetados.contains(candidato.Id())) { return false; }

        return atual.tipo() == TipoPonto.ORIGEM_FRETE
                && Objects.equals(atual.Id(), candidato.Id());
    }

}
