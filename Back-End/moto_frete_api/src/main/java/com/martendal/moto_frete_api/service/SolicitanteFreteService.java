package com.martendal.moto_frete_api.service;

import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosAtualizarSolicitanteFreteDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosCadastroSolicitanteFreteDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosResponseSolicitanteFreteDTO;
import com.martendal.moto_frete_api.entity.SolicitanteFrete;
import com.martendal.moto_frete_api.entity.frete.Frete;
import com.martendal.moto_frete_api.entity.frete.StatusFrete;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.exception.entities.*;
import com.martendal.moto_frete_api.repository.FreteRepository;
import com.martendal.moto_frete_api.repository.MotoboyRepository;
import com.martendal.moto_frete_api.repository.SolicitanteFreteRepository;
import com.martendal.moto_frete_api.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SolicitanteFreteService {

    private final SolicitanteFreteRepository repository;
    private final FreteRepository freteRepository;

    @Transactional
    public DadosResponseSolicitanteFreteDTO insert(Usuario usuario, DadosCadastroSolicitanteFreteDTO dados) {

        if (usuario == null) { throw new UsuarioNaoPodeSerNullException("Usuário não pode ser null"); }

        if (repository.existsByCpfOuCnpj(dados.cpfOuCnpj())) {
            if (dados.cpfOuCnpj().length() == 14) {
                throw new CnpjJaCadastradoException("CNPJ já cadastrado no sistema");
            }

            throw new CpfJaCadastradoException("CPF já cadastrado no sistema");
        }

        repository.save(new SolicitanteFrete(usuario, dados));

        return new DadosResponseSolicitanteFreteDTO(
                null,
                dados.nome(),
                null,
                dados.nrTelefone(),
                dados.dtNascimento()
        );
    }

    @Transactional
    public DadosResponseSolicitanteFreteDTO update(SolicitanteFrete solicitanteFrete, DadosAtualizarSolicitanteFreteDTO dados) {

        if (solicitanteFrete == null) { throw new NaoEncontradoException("Solicitante frete não encontardo");}

        if (dados.nome() != null && !dados.nome().isBlank()) { solicitanteFrete.setNome(dados.nome()); }

        if (dados.nrTelefone() != null && !dados.nrTelefone().isBlank()) { solicitanteFrete.setNrTelefone(dados.nrTelefone()); }

        if (dados.dtNascimento() != null) { solicitanteFrete.setDtNascimento(dados.dtNascimento()); }

        repository.save(solicitanteFrete);

        return new DadosResponseSolicitanteFreteDTO(
                null,
                solicitanteFrete.getNome(),
                solicitanteFrete.getUsuario().getLogin(),
                solicitanteFrete.getNrTelefone(),
                solicitanteFrete.getDtNascimento()
        );
    }

    @Transactional
    public Page<DadosResponseSolicitanteFreteDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(solicitante -> new DadosResponseSolicitanteFreteDTO(
                        null,
                        solicitante.getNome(),
                        solicitante.getUsuario().getLogin(),
                        solicitante.getNrTelefone(),
                        solicitante.getDtNascimento()
                ));
    }

    /**
     *
     * @param idUsuario Id da entidade usuário que está associado ao solicitante de frete
     * @return
     */
    @Transactional
    public DadosResponseSolicitanteFreteDTO findByUserId(Long idUsuario) {
        SolicitanteFrete solicitanteFrete = repository.findByUsuario_Id(idUsuario)
                .orElseThrow(
                        () -> new NaoEncontradoException("Solcitante de frete não encontrado com id " + idUsuario));

        return new DadosResponseSolicitanteFreteDTO(
                solicitanteFrete.getId(),
                solicitanteFrete.getNome(),
                solicitanteFrete.getCpfOuCnpj(),
                solicitanteFrete.getNrTelefone(),
                solicitanteFrete.getDtNascimento()
        );
    }

    @Transactional
    public void delete(SolicitanteFrete solicitanteFrete) {

        if (solicitanteFrete == null) { throw new NaoEncontradoException("Solicitante frete não encontardo");}

        var frete = freteRepository.findByCriador_Id(solicitanteFrete.getId());

        if (frete != null && frete.getStatus() == StatusFrete.ACEITO) {
            throw new NaoPodeSerDeletadoException("Não pode deletar solicitante de frete com fretes aceitos por motoboys");
        }

        repository.delete(solicitanteFrete);
    }

}
