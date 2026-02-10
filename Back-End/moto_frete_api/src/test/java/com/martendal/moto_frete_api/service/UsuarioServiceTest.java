package com.martendal.moto_frete_api.service;

import com.martendal.moto_frete_api.dto.DadosTokenDTO;
import com.martendal.moto_frete_api.dto.motoboy.DadosCadastroMotoboyDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosCadastroSolicitanteFreteDTO;
import com.martendal.moto_frete_api.dto.usuario.DadosAtualizarUsuarioDTO;
import com.martendal.moto_frete_api.dto.usuario.DadosLoginUsuarioDTO;
import com.martendal.moto_frete_api.dto.usuario.DadosRegistroUsuarioDTO;
import com.martendal.moto_frete_api.dto.usuario.DadosResponseUsuarioDTO;
import com.martendal.moto_frete_api.entity.Motoboy;
import com.martendal.moto_frete_api.entity.SolicitanteFrete;
import com.martendal.moto_frete_api.entity.frete.Frete;
import com.martendal.moto_frete_api.entity.frete.StatusFrete;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.exception.autenticacao.RoleInvalidaException;
import com.martendal.moto_frete_api.exception.entities.LoginNaoEncontradoException;
import com.martendal.moto_frete_api.exception.entities.NaoEncontradoException;
import com.martendal.moto_frete_api.exception.entities.frete.FreteExistenteParaCriadorException;
import com.martendal.moto_frete_api.exception.autenticacao.LoginJaExisteException;
import com.martendal.moto_frete_api.infra.security.TokenService;
import com.martendal.moto_frete_api.repository.FreteRepository;
import com.martendal.moto_frete_api.repository.MotoboyRepository;
import com.martendal.moto_frete_api.repository.SolicitanteFreteRepository;
import com.martendal.moto_frete_api.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @InjectMocks private UsuarioService service;

    @Mock private UsuarioRepository usuarioRepository;

    @Mock private FreteRepository freteRepository;

    @Mock private SolicitanteFreteRepository solicitanteFreteRepository;

    @Mock private MotoboyRepository motoboyRepository;

    @Mock private AuthenticationManager authenticationManager;

    @Mock private TokenService tokenService;

    @Mock private MotoboyService motoboyService;

    @Mock private SolicitanteFreteService solicitanteFreteService;

    private Usuario usuario;
    private Usuario usuarioSolicitanteFrete;
    private Usuario usuarioMotoboy;
    private DadosRegistroUsuarioDTO dadosRegistroSolicitanteFrete;
    private DadosRegistroUsuarioDTO dadosRegistroMotoboy;
    private SolicitanteFrete solicitanteFrete;
    private DadosCadastroSolicitanteFreteDTO dadosCadastroSolicitanteFrete;
    private Motoboy motoboy;
    private DadosCadastroMotoboyDTO dadosCadastroMotoboy;

    @BeforeEach
    void setup() {
        usuario = new Usuario("luiz@email.com", "senha123", RoleUsuario.SOLICITANTE_FRETE);
        usuario.setId(1L);

        usuarioMotoboy = new Usuario();
        usuarioMotoboy.setRole(RoleUsuario.MOTOBOY);

        dadosCadastroMotoboy = new DadosCadastroMotoboyDTO(
                "jefersson",
                "98765432100",
                "123456789",
                LocalDate.of(2000,10,8),
                "honda cg 160",
                "yxa25a2",
                "2020"
        );

        motoboy = new Motoboy(dadosCadastroMotoboy, usuarioMotoboy);

        usuarioSolicitanteFrete = new Usuario();
        usuarioSolicitanteFrete.setRole(RoleUsuario.SOLICITANTE_FRETE);

        dadosCadastroSolicitanteFrete = new DadosCadastroSolicitanteFreteDTO(
                "jefersson",
                "98765432100",
                "123456789",
                LocalDate.of(2000,10,8)
        );

        solicitanteFrete = new SolicitanteFrete(usuarioSolicitanteFrete, dadosCadastroSolicitanteFrete);

        dadosRegistroSolicitanteFrete = new DadosRegistroUsuarioDTO(
                "luiz@email.com",
                "senha123",
                "solicitante_frete",
                null,
                dadosCadastroSolicitanteFrete);

        dadosRegistroMotoboy = new DadosRegistroUsuarioDTO(
                "luiz@email.com",
                "senha123",
                "solicitante_frete",
                dadosCadastroMotoboy,
                null);
    }

    @Nested class Register {

        @Test
        @DisplayName("Deve registrar usuário com sucesso")
        void teste01() {

            when(usuarioRepository.existsByLogin("luiz@email.com"))
                    .thenReturn(false);

            DadosResponseUsuarioDTO response = service.register(dadosRegistroSolicitanteFrete);

            assertNotNull(response);
            assertEquals("luiz@email.com", response.login());
            assertEquals(RoleUsuario.SOLICITANTE_FRETE, response.role());

            verify(usuarioRepository).save(any(Usuario.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando registrar usuário com login cadastrado no sistema")
        void teste02() {

            when(usuarioRepository.existsByLogin("luiz@email.com"))
                    .thenReturn(true);

            assertThrows(LoginJaExisteException.class,
                    () -> service.register(dadosRegistroMotoboy));
        }

        @Test
        @DisplayName("Deve lançar exceção quando registrar usuário com role inválida")
        void teste03() {
            var dadosRegistroInvalido = new DadosRegistroUsuarioDTO(
                    "luiz@email.com",
                    "senha123",
                    "pedreiro",
                    null,
                    dadosCadastroSolicitanteFrete);

            when(usuarioRepository.existsByLogin("luiz@email.com"))
                    .thenReturn(false);

            assertThrows(RoleInvalidaException.class,
                    () -> service.register(dadosRegistroInvalido));
        }

    }

    @Nested class Login {
        @Test
        @DisplayName("Deve realizar login com sucesso")
        void teste01() {

            var dadosLogin = new DadosLoginUsuarioDTO("luiz@email.com", "senha123");
            var authentication = new UsernamePasswordAuthenticationToken(usuario, null);
            var dadosToken = new DadosTokenDTO(
                    1L,
                    "luiz@email.com",
                    RoleUsuario.SOLICITANTE_FRETE,
                    null,
                    null
            );

            when(usuarioRepository.existsByLogin(dadosLogin.login()))
                    .thenReturn(true);
            when(authenticationManager.authenticate(any()))
                    .thenReturn(authentication);
            when(tokenService.gerarToken(any(DadosTokenDTO.class)))
                    .thenReturn("TOKEN_JWT");

            String token = service.login(dadosLogin);

            assertEquals("TOKEN_JWT", token);
        }

        @Test
        @DisplayName("Deve lançar exceção se não encontrar usuário com login")
        void teste02() {

            var dto = new DadosLoginUsuarioDTO("inexistente", "123");

            when(usuarioRepository.existsByLogin("inexistente"))
                    .thenReturn(false);

            assertThrows(LoginNaoEncontradoException.class,
                    () -> service.login(dto));
        }
    }

    @Nested class Update {
        @Test
        @DisplayName("Deve atualizar usuário com sucesso")
        void teste01() {

            usuario.setRole(RoleUsuario.MOTOBOY);

            var dadosAtualizar = new DadosAtualizarUsuarioDTO(
                    "luiz.atualizado@email",
                    "novaSenha",
                    null,
                    null);

            when(usuarioRepository.findById(1L))
                    .thenReturn(Optional.of(usuario));

            when(usuarioRepository.existsByLogin("luiz.atualizado@email"))
                    .thenReturn(false);

            DadosResponseUsuarioDTO response = service.update(1L, dadosAtualizar);

            assertEquals("luiz.atualizado@email", response.login());
            assertEquals(RoleUsuario.MOTOBOY, response.role());

            verify(usuarioRepository).save(usuario);
        }

        @Test
        @DisplayName("Deve lançar exceção quando não encontrar usuário para atualizar")
        void teste02() {
            var dadosAtualizar = new DadosAtualizarUsuarioDTO(
                    "luiz.atualizado@email",
                    "novaSenha",
                    null,
                    null);

            when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> service.update(1L, dadosAtualizar));
        }

        @Test
        @DisplayName("Deve lançar exceção quando login já esta cadastrado no sistema")
        void teste03() {

            var dto = new DadosAtualizarUsuarioDTO(
                    "luiz@email",
                    "senha123",
                    null,
                    null);

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(usuarioRepository.existsByLogin("luiz@email")).thenReturn(true);

            assertThrows(LoginJaExisteException.class,
                    () -> service.update(1L, dto));
        }

        @Test
        @DisplayName("Deve atualizar usuário com sucesso, passando só um campo")
        void teste05() {

            var dadosAtualizar = new DadosAtualizarUsuarioDTO(
                    "luizAtualiza@email.com",
                    null,
                    null,
                    null);

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));

            DadosResponseUsuarioDTO response = service.update(1L, dadosAtualizar);

            assertEquals("luizAtualiza@email.com", response.login());
            assertEquals(RoleUsuario.SOLICITANTE_FRETE, response.role());

            verify(usuarioRepository).save(usuario);
        }

    }

    @Nested class FindAll {

        @Test
        @DisplayName("Deve listar usuários com sucesso")
        void teste01() {

            Page<Usuario> page = new PageImpl<>(List.of(usuario));

            when(usuarioRepository.findAll(any(PageRequest.class))).thenReturn(page);

            Page<DadosResponseUsuarioDTO> response = service.findAll(PageRequest.of(0, 10));

            assertEquals(1, response.getTotalElements());
            assertEquals("luiz@email.com", response.getContent().get(0).login());
        }
    }

    @Nested class Delete {

        @Test
        @DisplayName("Deve deletar usuário com sucesso")
        void teste01() {

            usuario.setRole(RoleUsuario.MOTOBOY);

            when(usuarioRepository.findById(1L))
                    .thenReturn(Optional.of(usuario));

            when(motoboyRepository.findByUsuario_Id(1L))
                    .thenReturn(Optional.of(motoboy));


            service.delete(1L);

            verify(usuarioRepository).delete(usuario);
        }

        @Test
        @DisplayName("Deve lançar exceção quando não encontrar usuário")
        void teste02() {

            when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> service.delete(1L));

        }

//        @Test
//        @DisplayName("Deve lançar exceção quando usuário tem frete associado")
//        void teste03() {
//
//            usuario.setRole(RoleUsuario.SOLICITANTE_FRETE);
//
//            var frete = new Frete();
//            frete.setStatus(StatusFrete.ACEITO);
//
//            when(usuarioRepository.findById(1L))
//                    .thenReturn(Optional.of(usuario));
//
//            when(solicitanteFreteRepository.findByUsuario_Id(1L))
//                    .thenReturn(Optional.of(solicitanteFrete));
//
//            when(freteRepository.findByCriador_Id(2L))
//                    .thenReturn(frete);
//
//            assertThrows(FreteExistenteParaCriadorException.class,
//                    () -> service.delete(1L));
//        }

        @Test
        @DisplayName("Deve deletar usuário com sucesso, se for solicitante de frete")
        void teste04() {

            usuario.setRole(RoleUsuario.SOLICITANTE_FRETE);

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(solicitanteFreteRepository.findByUsuario_Id(1L)).thenReturn(Optional.of(solicitanteFrete));

            service.delete(1L);


        }

        @Test
        @DisplayName("Deve deletar usuário com sucesso, se for motoboy")
        void teste05() {

            usuario.setRole(RoleUsuario.MOTOBOY);

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(motoboyRepository.findByUsuario_Id(1L)).thenReturn(Optional.of(motoboy));

            service.delete(1L);

        }
    }

}