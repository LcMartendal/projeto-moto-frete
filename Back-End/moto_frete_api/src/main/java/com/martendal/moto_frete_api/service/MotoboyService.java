package com.martendal.moto_frete_api.service;

import com.martendal.moto_frete_api.dto.motoboy.*;
import com.martendal.moto_frete_api.entity.Motoboy;
import com.martendal.moto_frete_api.entity.frete.Frete;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.exception.entities.*;
import com.martendal.moto_frete_api.exception.entities.motoboy.DadosVeiculoInvalidosException;
import com.martendal.moto_frete_api.repository.FreteRepository;
import com.martendal.moto_frete_api.repository.MotoboyRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class MotoboyService {

    //Apaguei imports e usuarioRepository
    private final MotoboyRepository repository;
    private final FreteRepository freteRepository;

    @Transactional
    public DadosResponseMotoboyDTO insert(Usuario usuario, DadosCadastroMotoboyDTO dados) {

        if (usuario == null) { throw new UsuarioNaoPodeSerNullException("Usuário"); }

        if (repository.existsByCpf(dados.cpf())) { throw new CpfJaCadastradoException("Cpf já cadastrado no sistema"); }

        int ano_veiculo = Integer.parseInt(dados.anoVeiculo());
        if (ano_veiculo < 1980 || ano_veiculo > LocalDate.now().getYear()) {
            throw new DadosVeiculoInvalidosException("Ano da moto inválido: " + dados.anoVeiculo());
        }

        repository.save(new Motoboy(dados, usuario));

        return new DadosResponseMotoboyDTO(
                null,
                dados.nome(),
                null,
                dados.nrTelefone(),
                null,
                dados.modeloVeiculo(),
                dados.placaVeiculo(),
                Integer.parseInt(dados.anoVeiculo()),
                null
        );
    }

    @Transactional
    public Page<DadosResponseMotoboyDTO> findAll(Pageable pageable) {

        return repository.findAll(pageable)
                .map(motoboy -> new DadosResponseMotoboyDTO(
                        null,
                        motoboy.getNome(),
                        null,
                        motoboy.getNrTelefone(),
                        motoboy.getDtNascimento(),
                        motoboy.getModeloVeiculo(),
                        motoboy.getPlacaVeiculo(),
                        motoboy.getAnoVeiculo(),
                        new DadosLocalizacaoMotoboyDTO(
                                motoboy.getLatitude(),
                                motoboy.getLongitude()
                        ))
                );
    }

    //Validar se cpf for valido e não esta sendo usado ***RETIRADO***
    //Retirei findByusuario_id
    @Transactional
    public DadosResponseMotoboyDTO update(Motoboy motoboy, DadosAtualizarMotoboyDTO dados) {

        if (motoboy == null) { throw new NaoEncontradoException("Motoboy não encontrado"); }

        if(dados.nome() != null && !dados.nome().isBlank()) { motoboy.setNome(dados.nome()); }

        if(dados.nrTelefone() != null && !dados.nrTelefone().isBlank()) { motoboy.setNrTelefone(dados.nrTelefone()); }

        if(dados.dtNascimento() != null) { motoboy.setDtNascimento(dados.dtNascimento()); }

        if(dados.modeloVeiculo() != null && !dados.modeloVeiculo().isBlank()) { motoboy.setModeloVeiculo(dados.modeloVeiculo()); }

        if(dados.placaVeiculo() != null && !dados.placaVeiculo().isBlank()) { motoboy.setPlacaVeiculo(dados.placaVeiculo()); }

        if(dados.anoVeiculo() != null && !dados.anoVeiculo().isBlank()) {
            int ano_veiculo = Integer.parseInt(dados.anoVeiculo());

            if (ano_veiculo < 1980 || ano_veiculo > LocalDate.now().getYear()) {
                throw new DadosVeiculoInvalidosException("Ano da moto inválido: " + dados.anoVeiculo());

            } else motoboy.setAnoVeiculo(ano_veiculo);
        }

        repository.save(motoboy);

        return new DadosResponseMotoboyDTO(
                null,
                motoboy.getNome(),
                null,
                motoboy.getNrTelefone(),
                motoboy.getDtNascimento(),
                motoboy.getModeloVeiculo(),
                motoboy.getPlacaVeiculo(),
                motoboy.getAnoVeiculo(),
                null);
    }

    /**
     *
     * @param idUsuario Id da entidade usuário que está associado ao motoboy
     * @return
     */
    @Transactional
    public DadosResponseMotoboyDTO findByUserId(Long idUsuario) {

        Motoboy motoboy = repository.findByUsuario_Id(idUsuario)
                .orElseThrow(() -> new NaoEncontradoException("Motoboy não encontrado"));

        return new DadosResponseMotoboyDTO(
                motoboy.getId(),
                motoboy.getNome(),
                motoboy.getCpf(), 
                motoboy.getNrTelefone(),
                motoboy.getDtNascimento(),
                motoboy.getModeloVeiculo(),
                motoboy.getPlacaVeiculo(),
                motoboy.getAnoVeiculo(),
                null);
    }

    @Transactional
    public DadosResponseLocalizacaoMotoboyDTO updateLocation(Long id, DadosAtualizarLocalizacaoMotoboyDTO dados) {

        Motoboy motoboy = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Motoboy não encontrado com id " + id));

        motoboy.setLatitude(dados.latitude());
        motoboy.setLongitude(dados.longitude());

        repository.save(motoboy);

        return new DadosResponseLocalizacaoMotoboyDTO(
                motoboy.getId(),
                motoboy.getNome(),
                motoboy.getLatitude(),
                motoboy.getLongitude());
    }

    @Transactional
    public void delete(Motoboy motoboy) {

        if (motoboy == null) { throw new NaoEncontradoException("Motoboy não encontrado"); }

        if (freteRepository.existsByMotoboy_Id(motoboy.getId())) {
            throw new NaoPodeSerDeletadoException("Há fretes aceitos pelo motoboy, o que impossibilita ser deletado");
        }

        repository.delete(motoboy);
    }

    @Transactional
    public DadosResponseRelatorioFreteMotoboyDTO generateMotoboyMonthlyReport(Long id) {
        var fretes = freteRepository.findAllFreteConcluidoDoMesAtualPorMotoboyId(id);

        int totalCorridas = fretes.size();
        double ganhos = 0;
        double kmsPercorridos = 0;

        for(Frete f: fretes) {
            ganhos += f.getValor();
            kmsPercorridos += f.getDistanciaKm();
        }

        return new DadosResponseRelatorioFreteMotoboyDTO(
                totalCorridas,
                BigDecimal.valueOf(ganhos).setScale(2, RoundingMode.HALF_EVEN).doubleValue(),
                BigDecimal.valueOf(kmsPercorridos).setScale(2, RoundingMode.HALF_EVEN).doubleValue()
        );
    }

}
