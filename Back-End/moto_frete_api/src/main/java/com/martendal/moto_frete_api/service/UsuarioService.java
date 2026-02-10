package com.martendal.moto_frete_api.service;

import com.martendal.moto_frete_api.dto.DadosTokenDTO;
import com.martendal.moto_frete_api.dto.motoboy.DadosResponseMotoboyDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosResponseSolicitanteFreteDTO;
import com.martendal.moto_frete_api.dto.usuario.*;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.exception.autenticacao.LoginJaExisteException;
import com.martendal.moto_frete_api.exception.autenticacao.RoleInvalidaException;
import com.martendal.moto_frete_api.exception.entities.DataDeNascimentoInvalidaException;
import com.martendal.moto_frete_api.exception.entities.LoginNaoEncontradoException;
import com.martendal.moto_frete_api.exception.entities.NaoEncontradoException;
import com.martendal.moto_frete_api.infra.security.TokenService;
import com.martendal.moto_frete_api.repository.FreteRepository;
import com.martendal.moto_frete_api.repository.MotoboyRepository;
import com.martendal.moto_frete_api.repository.SolicitanteFreteRepository;
import com.martendal.moto_frete_api.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repository;
    private final SolicitanteFreteRepository solicitanteFreteRepository;
    private final MotoboyRepository motoboyRepository;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final MotoboyService motoboyService;
    private final SolicitanteFreteService solicitanteFreteService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();


    @Transactional
    public DadosResponseUsuarioDTO register(DadosRegistroUsuarioDTO dados) {

        if (repository.existsByLogin(dados.login())) {
            throw new LoginJaExisteException();
        }

        String roleNormalizada = dados.role().toUpperCase().replaceAll("\\s+", "_");

        RoleUsuario role;
        try {
            role = RoleUsuario.valueOf(roleNormalizada);
        } catch (IllegalArgumentException e) {
            throw new RoleInvalidaException(
                    "Role inválida. Use: ADMIN, MOTOBOY ou SOLICITANTE_FRETE"
            );
        }

        // 🔒 Validação de idade ANTES de salvar
        if (role == RoleUsuario.MOTOBOY) {
            validarIdade(dados.dadosMotoboy().dtNascimento());
        }

        if (role == RoleUsuario.SOLICITANTE_FRETE) {
            validarIdade(dados.dadosSolicitanteFrete().dtNascimento());
        }

        Usuario usuario = new Usuario(
                dados.login(),
                passwordEncoder.encode(dados.senha()),
                role
        );

        repository.save(usuario);

        DadosResponseMotoboyDTO motoboy = null;
        DadosResponseSolicitanteFreteDTO solicitante = null;

        if (role == RoleUsuario.MOTOBOY) {
            motoboy = motoboyService.insert(usuario, dados.dadosMotoboy());
        } else if (role == RoleUsuario.SOLICITANTE_FRETE) {
            solicitante = solicitanteFreteService.insert(usuario, dados.dadosSolicitanteFrete());
        }

        return new DadosResponseUsuarioDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getRole(),
                motoboy,
                solicitante
        );
    }

    @Transactional
    public String login(DadosLoginUsuarioDTO dados) {

        if (!repository.existsByLogin(dados.login())) {
            throw new LoginNaoEncontradoException("E-mail não cadastrado.");
        }

        var authToken =
                new UsernamePasswordAuthenticationToken(dados.login(), dados.senha());

        var authentication = authenticationManager.authenticate(authToken);
        Usuario usuario = (Usuario) authentication.getPrincipal();

        return tokenService.gerarToken(montarDadosToken(usuario));
    }


    @Transactional
    public DadosResponseUsuarioDTO update(Long id, DadosAtualizarUsuarioDTO dados) {

        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado com id " + id));

        if (dados.login() != null && !dados.login().isBlank()
                && !dados.login().equals(usuario.getLogin())
                && repository.existsByLogin(dados.login())) {
            throw new LoginJaExisteException();
        }

        if (dados.login() != null && !dados.login().isBlank()) {
            usuario.setLogin(dados.login());
        }

        if (dados.senha() != null && !dados.senha().isBlank()) {
            usuario.setSenha(passwordEncoder.encode(dados.senha()));
        }

        repository.save(usuario);

        DadosResponseMotoboyDTO motoboy = null;
        DadosResponseSolicitanteFreteDTO solicitante = null;

        if (usuario.getRole() == RoleUsuario.MOTOBOY && dados.dadosMotoboy() != null) {
            validarIdade(dados.dadosMotoboy().dtNascimento());

            var m = motoboyRepository.findByUsuario_Id(usuario.getId())
                    .orElseThrow(() -> new NaoEncontradoException("Motoboy não encontrado"));

            motoboy = motoboyService.update(m, dados.dadosMotoboy());
        }

        if (usuario.getRole() == RoleUsuario.SOLICITANTE_FRETE && dados.dadosSolicitanteFrete() != null) {
            validarIdade(dados.dadosSolicitanteFrete().dtNascimento());

            var s = solicitanteFreteRepository.findByUsuario_Id(usuario.getId())
                    .orElseThrow(() -> new NaoEncontradoException("Solicitante de frete não encontrado"));

            solicitante = solicitanteFreteService.update(s, dados.dadosSolicitanteFrete());
        }

        return new DadosResponseUsuarioDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getRole(),
                motoboy,
                solicitante
        );
    }


    @Transactional
    public Page<DadosResponseUsuarioDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(u -> new DadosResponseUsuarioDTO(
                        u.getId(),
                        u.getLogin(),
                        u.getRole(),
                        null,
                        null));
    }

    @Transactional
    public DadosResponseUsuarioDTO findById(Long id) {
        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado com id " + id));

        DadosResponseMotoboyDTO responseMotoboy = null;
        DadosResponseSolicitanteFreteDTO responseSolicitanteFrete = null;

        if (usuario.getRole() == RoleUsuario.MOTOBOY) {
            responseMotoboy = motoboyService.findByUserId(usuario.getId());
        } else if (usuario.getRole() == RoleUsuario.SOLICITANTE_FRETE) {
            responseSolicitanteFrete = solicitanteFreteService.findByUserId(usuario.getId());
        }

        return new DadosResponseUsuarioDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getRole(),
                responseMotoboy,
                responseSolicitanteFrete
        );
    }

    @Transactional
    public DadosResponseUsuarioDTO findByLogin(String login) {
        Usuario usuario = repository.findByLogin(login)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado com login " + login));

        DadosResponseMotoboyDTO responseMotoboy = null;
        DadosResponseSolicitanteFreteDTO responseSolicitanteFrete = null;

        if (usuario.getRole() == RoleUsuario.MOTOBOY) {
            responseMotoboy = motoboyService.findByUserId(usuario.getId());
        } else if (usuario.getRole() == RoleUsuario.SOLICITANTE_FRETE) {
            responseSolicitanteFrete = solicitanteFreteService.findByUserId(usuario.getId());
        }

        return new DadosResponseUsuarioDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getRole(),
                responseMotoboy,
                responseSolicitanteFrete
        );
    }

    @Transactional
    public void delete(Long id) {

        Usuario usuario = repository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Usuário não encontrado com id " + id));

        if (usuario.getRole() == RoleUsuario.MOTOBOY) {
            var m = motoboyRepository.findByUsuario_Id(id)
                    .orElseThrow(() -> new NaoEncontradoException("Motoboy não encontrado"));

            motoboyService.delete(m);

        } else if (usuario.getRole() == RoleUsuario.SOLICITANTE_FRETE) {
            var s = solicitanteFreteRepository.findByUsuario_Id(id)
                    .orElseThrow(() -> new NaoEncontradoException("Solicitante de frete não encontrado"));

            solicitanteFreteService.delete(s);
        }

        repository.delete(usuario);

    }

    @Transactional
    public DadosResponseUsuarioDTO getAuthenticatedUser(Usuario usuario) {
        DadosResponseMotoboyDTO responseMotoboy = null;
        DadosResponseSolicitanteFreteDTO responseSolicitanteFrete = null;

        if (usuario.getRole() == RoleUsuario.MOTOBOY) {
            responseMotoboy = motoboyService.findByUserId(usuario.getId());
        } else if (usuario.getRole() == RoleUsuario.SOLICITANTE_FRETE) {
            responseSolicitanteFrete = solicitanteFreteService.findByUserId(usuario.getId());
        }

        return new DadosResponseUsuarioDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getRole(),
                responseMotoboy,
                responseSolicitanteFrete
        );
    }

    private DadosTokenDTO montarDadosToken(Usuario usuario) {

        DadosResponseMotoboyDTO motoboy = null;
        DadosResponseSolicitanteFreteDTO solicitante = null;

        if (usuario.getRole() == RoleUsuario.MOTOBOY) {
            motoboy = motoboyRepository.findByUsuario_Id(usuario.getId())
                    .map(m -> new DadosResponseMotoboyDTO(
                            m.getId(),
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null
                    )).orElse(null);

        } else if (usuario.getRole() == RoleUsuario.SOLICITANTE_FRETE) {
            solicitante = solicitanteFreteRepository
                    .findByUsuario_Id(usuario.getId())
                    .map(s -> new DadosResponseSolicitanteFreteDTO(
                            s.getId(),
                            null,
                            null,
                            null,
                            null
                    ))
                    .orElse(null);
        }

        return new DadosTokenDTO(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getRole(),
                motoboy,
                solicitante
        );
    }

    private void validarIdade(LocalDate dataNascimento) {
        if (dataNascimento == null) {
            throw new DataDeNascimentoInvalidaException("Data de nascimento obrigatória");
        }

        if (Period.between(dataNascimento, LocalDate.now()).getYears() < 18) {
            throw new DataDeNascimentoInvalidaException("Idade mínima permitida é de 18 anos");
        }
    }



}
