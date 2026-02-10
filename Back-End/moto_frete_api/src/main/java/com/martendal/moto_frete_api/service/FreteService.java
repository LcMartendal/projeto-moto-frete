package com.martendal.moto_frete_api.service;

import com.martendal.moto_frete_api.dto.motoboy.DadosLocalizacaoMotoboyDTO;
import com.martendal.moto_frete_api.entity.Motoboy;
import com.martendal.moto_frete_api.entity.SolicitanteFrete;
import com.martendal.moto_frete_api.entity.frete.Frete;
import com.martendal.moto_frete_api.entity.frete.StatusFrete;
import com.martendal.moto_frete_api.dto.frete.DadosInserirFreteDTO;
import com.martendal.moto_frete_api.dto.frete.DadosResponseFreteDTO;
import com.martendal.moto_frete_api.dto.motoboy.DadosAtualizarLocalizacaoMotoboyDTO;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.exception.entities.NaoPodeSerDeletadoException;
import com.martendal.moto_frete_api.exception.entities.frete.*;
import com.martendal.moto_frete_api.exception.entities.motoboy.LocalizacaoMotoboyNaoInformadaException;
import com.martendal.moto_frete_api.exception.rota.EnderecoNaoEncontradoException;
import com.martendal.moto_frete_api.repository.MotoboyRepository;
import com.martendal.moto_frete_api.repository.SolicitanteFreteRepository;
import com.martendal.moto_frete_api.dto.rota.PontoRota;
import com.martendal.moto_frete_api.dto.rota.RotaResumoDTO;
import com.martendal.moto_frete_api.repository.UsuarioRepository;
import com.martendal.moto_frete_api.service.rotas.util.ExtraidorResumoRota;
import com.martendal.moto_frete_api.service.rotas.util.ObtedorEMapeadorDeRota;
import com.martendal.moto_frete_api.service.rotas.RotaService;
import com.martendal.moto_frete_api.exception.entities.NaoEncontradoException;
import com.martendal.moto_frete_api.repository.FreteRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FreteService {

    private final FreteRepository freteRepository;
    private final MotoboyRepository motoboyRepository;
    private final SolicitanteFreteRepository solicitanteFreteRepository;
    private final UsuarioRepository usuarioRepository;
    private final RotaService rotaService;
    private final ExtraidorResumoRota resumoRota;
    private final ObtedorEMapeadorDeRota rotaMapeada;

    @Value("${motofrete.tarifa-por-km}")
    private double tarifaKm;

    @Transactional
    public DadosResponseFreteDTO insert(DadosInserirFreteDTO dados) {

        if (freteRepository.hasFiveOrMoreFretesCriador(dados.criadorId())) {
            throw new LimiteDeFretesException("Limite de fretes, delete ou espere algum frete ser concluido para inserir mais");
        }

        SolicitanteFrete solicitanteFrete = solicitanteFreteRepository.findById(dados.criadorId())
                .orElseThrow(() -> new NaoEncontradoException("Usuário solicitante de frete não encontrado com id " + dados.criadorId()));

        if(dados.destino().isBlank() || dados.origem().isBlank()){
            throw new DadosOrigemOuDestinoNaoPodeInvalidosException("Dados origem e destino do frete não pode ser null");
        }

        if (dados.origem().equals(dados.destino())) {
            throw new DadosOrigemOuDestinoNaoPodeInvalidosException("Endereço origem e destino não podem ser os mesmos");
        }

        double[] coordenadasOrigem = rotaService.gerarCoordenadas(dados.origem());
        double[] coordenadasDestino = rotaService.gerarCoordenadas(dados.destino());

        if( freteRepository.existsByCriadorAndRota(
            dados.criadorId(),
            coordenadasOrigem[1],
            coordenadasOrigem[0],
            coordenadasDestino[1],
            coordenadasDestino[0]
        )) {
            throw new FreteJaSolicitadoParaEssasLocalidadesException("Já foi solicitado frete para as mesmo local origem e destino");
        }

        Frete frete = new Frete(dados, StatusFrete.PENDENTE, solicitanteFrete, coordenadasOrigem[1],
                coordenadasOrigem[0], coordenadasDestino[1], coordenadasDestino[0]);

        List<double[]> coordenadas = new ArrayList<>();

        coordenadas.add(coordenadasOrigem);
        coordenadas.add(coordenadasDestino);

        RotaResumoDTO resumo = resumoRota.extrairResumoRota(rotaService.calcularRota(coordenadas));

        double distanciaFrete;
        int casasDecimais = 3;

        if (resumo.distanciaKm() > 0) { casasDecimais = 2; }

        distanciaFrete = BigDecimal.valueOf(resumo.distanciaKm())
                .setScale(casasDecimais, RoundingMode.HALF_EVEN).doubleValue();

        double valorFrete = BigDecimal.valueOf(distanciaFrete * tarifaKm)
                .setScale(2, RoundingMode.HALF_EVEN).doubleValue();

        frete.setValor(valorFrete);
        frete.setDistanciaKm(distanciaFrete);
        frete.setDescricao(dados.descricao());
        frete.setDtConclusao(null);
        freteRepository.save(frete);

        return new DadosResponseFreteDTO(
                frete.getId(),
                solicitanteFrete.getNome(),
                null,
                dados.origem(),
                dados.destino(),
                frete.getDistanciaKm(),
                frete.getValor(),
                frete.getDescricao(),
                null,
                frete.getStatus()
        );
    }

    @Transactional
    public Page<DadosResponseFreteDTO> findAllPending(Pageable pageable, Long idMotoboy) {

        var motoboy = motoboyRepository.findById(idMotoboy)
                .orElseThrow(() -> new NaoEncontradoException("Motoboy não encontrado com id:" + idMotoboy));

        return freteRepository.findAllNearbyFreightsByRadius(pageable, motoboy.getLatitude(), motoboy.getLongitude(), StatusFrete.PENDENTE.toString(), 200.00)
                .map(frete -> new DadosResponseFreteDTO(
                        frete.getId(),
                        frete.getCriador().getNome(),
                        null,
                        frete.getOrigemEndereco(),
                        frete.getDestinoEndereco(),
                        frete.getDistanciaKm(),
                        frete.getValor(),
                        frete.getDescricao(),
                        null,
                        frete.getStatus()
                ));
    }

    @Transactional
    public Page<DadosResponseFreteDTO> findAllByStatusAndUserId(Pageable pageable, StatusFrete statusFrete, Long usuarioId) {

        var usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado com id: " + usuarioId));

        if (usuario.getRole() == RoleUsuario.MOTOBOY) {
            var m = motoboyRepository.findByUsuario_Id(usuarioId)
                    .orElseThrow(() -> new NaoEncontradoException("Motoboy não encontrado"));

            return freteRepository.findByStatusAndMotoboyId(pageable, statusFrete, m.getId())
                    .map(frete -> new DadosResponseFreteDTO(
                            frete.getId(),
                            frete.getCriador().getNome(),
                            null,
                            frete.getOrigemEndereco(),
                            frete.getDestinoEndereco(),
                            frete.getDistanciaKm(),
                            frete.getValor(),
                            frete.getDescricao(),
                            frete.getDtConclusao(),
                            frete.getStatus()
                    ));
        } else if (usuario.getRole() == RoleUsuario.SOLICITANTE_FRETE) {
            var s = solicitanteFreteRepository.findByUsuario_Id(usuarioId)
                    .orElseThrow(() -> new NaoEncontradoException("Solicitante de frete não encontrado"));

            return freteRepository.findByStatusAndCriadorId(pageable, statusFrete, s.getId())
                    .map(frete -> new DadosResponseFreteDTO(
                            frete.getId(),
                            frete.getCriador().getNome(),
                            null,
                            frete.getOrigemEndereco(),
                            frete.getDestinoEndereco(),
                            frete.getDistanciaKm(),
                            frete.getValor(),
                            frete.getDescricao(),
                            frete.getDtConclusao(),
                            frete.getStatus()
                    ));
        }

        return null;

    }

    @Transactional
    public void delete(Long frete_id) {

        Frete frete = freteRepository.findById(frete_id)
                        .orElseThrow(() -> new NaoEncontradoException("Frete não encontrado com id " + frete_id));

        if(frete.getStatus() == StatusFrete.ACEITO) {
            throw new NaoPodeSerDeletadoException("Fretes aceitos não podem ser deletados");
        }

        freteRepository.delete(frete);

    }

    @Transactional
    public DadosResponseFreteDTO accept(Long freteId, Long motoboyId) {

        if (freteRepository.hasFiveOrMoreFretesMotoboy(motoboyId)){
                throw new LimiteDeFretesException("Limite de fretes, conclua algum frete para aceitar mais");
        }

        Frete frete = freteRepository.findById(freteId)
                .orElseThrow(() -> new NaoEncontradoException("Frete não encontrado com id " + freteId));

        Motoboy motoboy = motoboyRepository.findById(motoboyId)
                .orElseThrow(() -> new NaoEncontradoException("Motoboy não encontrado com id " + motoboyId));

        if (motoboy.getLongitude() == null && motoboy.getLatitude() == null) {
            throw new LocalizacaoMotoboyNaoInformadaException("Localização do motoboy é obrigatório");
        }


        if (frete.getStatus() != StatusFrete.PENDENTE){
            throw new FreteNaoDisponivelException("Frete não está disponivel");
        }

        frete.setMotoboy(motoboy);
        frete.setStatus(StatusFrete.ACEITO);

        freteRepository.save(frete);

        return new DadosResponseFreteDTO(
                frete.getId(),
                frete.getCriador().getNome(),
                null,
                frete.getOrigemEndereco(),
                frete.getDestinoEndereco(),
                frete.getDistanciaKm(),
                frete.getValor(),
                frete.getDescricao(),
                frete.getDtConclusao(),
                frete.getStatus()
        );
    }

    @Transactional
    public DadosResponseFreteDTO conclude(Long id) {

        Frete frete = freteRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Frete não encontrado com id " + id));

        if (frete.getStatus() != StatusFrete.ACEITO){
            throw new FreteNaoPodeSerConcluidoException("Frete ja concluido ou não pode ser");
        }

        var motoboy = frete.getMotoboy();

        double distanciaMetros = calcularDistanciaEmMetros(
                motoboy.getLatitude(),
                motoboy.getLongitude(),
                frete.getDestinoLat(),
                frete.getDestinoLng()
        );

        //retirado para conseguir concluir fretes na apresentação
//        if (distanciaMetros > 200) {
//            throw new FreteNaoPodeSerConcluidoException(
//                    "Motoboy está a " + Math.round(distanciaMetros)
//                            + "m do destino. Máximo permitido: 200m."
//            );
//        }


        frete.setStatus(StatusFrete.CONCLUIDO);
        frete.setDtConclusao(LocalDate.now());
        freteRepository.save(frete);

        return new DadosResponseFreteDTO(
                frete.getId(),
                frete.getCriador().getNome(),
                null,
                frete.getOrigemEndereco(),
                frete.getDestinoEndereco(),
                frete.getDistanciaKm(),
                frete.getValor(),
                frete.getDescricao(),
                frete.getDtConclusao(),
                frete.getStatus()
        );

    }

    @Transactional
    public List<PontoRota> getRota(Long motoboyId) {

        Motoboy motoboy = motoboyRepository.findById(motoboyId)
                .orElseThrow(() -> new NaoEncontradoException("Motoboy não encontra com id "+ motoboyId));

        return rotaMapeada.obterRotaMotoboy(motoboy);
    }


    // Métodos auxiliares
    private static final double RAIO_TERRA_METROS = 6371000;

    private double calcularDistanciaEmMetros(
            double lat1, double lon1,
            double lat2, double lon2
    ) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2)
                * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return RAIO_TERRA_METROS * c;
    }


}
