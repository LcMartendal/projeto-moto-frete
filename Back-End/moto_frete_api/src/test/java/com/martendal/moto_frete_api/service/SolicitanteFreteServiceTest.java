package com.martendal.moto_frete_api.service;

import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosAtualizarSolicitanteFreteDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosCadastroSolicitanteFreteDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosResponseSolicitanteFreteDTO;
import com.martendal.moto_frete_api.entity.Motoboy;
import com.martendal.moto_frete_api.entity.SolicitanteFrete;
import com.martendal.moto_frete_api.entity.frete.Frete;
import com.martendal.moto_frete_api.entity.frete.StatusFrete;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.exception.entities.*;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitanteFreteServiceTest {

    @InjectMocks private SolicitanteFreteService service;

    @Mock private SolicitanteFreteRepository solicitanteFreteRepository;

    @Mock private UsuarioRepository usuarioRepository;

    @Mock private MotoboyRepository motoboyRepository;

    @Mock private FreteRepository freteRepository;

    private Usuario usuario;
    private SolicitanteFrete solicitanteFrete;

    @BeforeEach
    void setup() {

        usuario = new Usuario("jeferssor@email.com", "123456", RoleUsuario.SOLICITANTE_FRETE);
        usuario.setId(1L);

        var dadosSolicitanteFrete = new DadosCadastroSolicitanteFreteDTO(
                "jefersson",
                "123456789",
                "47 99222929",
                LocalDate.of(2000,10,8)
        );

        solicitanteFrete = new SolicitanteFrete(usuario, dadosSolicitanteFrete);
        solicitanteFrete.setId(1L);
    }

    @Nested class Insert {

        @Test
        @DisplayName("Deve cadastrar solicitante de frete com sucesso")
        void teste01() {

            var dadosCadastro = new DadosCadastroSolicitanteFreteDTO(
                    "joao",
                    "98765432100",
                    "123456789",
                    LocalDate.of(1999,9,8)
            );

            when(solicitanteFreteRepository.existsByCpfOuCnpj(dadosCadastro.cpfOuCnpj()))
                    .thenReturn(false);

            var response = service.insert(usuario, dadosCadastro);

            assertEquals("joao", response.nome());
            assertEquals("123456789", response.nrTelefone());
            assertEquals(LocalDate.of(1999,9,8), response.dtNascimento());

            verify(solicitanteFreteRepository).save(any(SolicitanteFrete.class));
        }

        @Test
        @DisplayName("Deve lançar exceção ao cadastrar solicitante de frete e não ter usuário")
        void teste02() {

            var dadosCadastro = new DadosCadastroSolicitanteFreteDTO(
                    "joao",
                    "98765432100",
                    "123456789",
                    LocalDate.of(1999,9,8)
            );


            assertThrows(UsuarioNaoPodeSerNullException.class,
                    () -> service.insert(null, dadosCadastro));
        }

        @Test
        @DisplayName("Deve lançar exceção ao cadastrar solicitante de frete e cpf ja está cadastrado no sistema")
        void teste03() {

            var dadosCadastro = new DadosCadastroSolicitanteFreteDTO(
                    "joao",
                    "98765432100",
                    "123456789",
                    LocalDate.of(1999,9,8)
            );

            when(solicitanteFreteRepository.existsByCpfOuCnpj(dadosCadastro.cpfOuCnpj()))
                    .thenReturn(true);

            assertThrows(CpfJaCadastradoException.class,
                    () -> service.insert(usuario, dadosCadastro));
        }

        @Test
        @DisplayName("Deve lançar exceção ao cadastrar solicitante de frete e cnpj ja está cadastrado no sistema")
        void teste05() {

            var dadosCadastro = new DadosCadastroSolicitanteFreteDTO(
                    "joao",
                    "11222333000181",
                    "123456789",
                    LocalDate.of(1999,9,8)
            );

            when(solicitanteFreteRepository.existsByCpfOuCnpj(dadosCadastro.cpfOuCnpj()))
                    .thenReturn(true);

            assertThrows(CnpjJaCadastradoException.class,
                    () -> service.insert(usuario, dadosCadastro));
        }

    }

    @Nested class Update {

        @Test
        @DisplayName("Deve atualizar solicitante de frete com sucesso")
        void teste01() {

            var dadosAtualizar = new DadosAtualizarSolicitanteFreteDTO(
                    "jefferson atualizado",
                    null,
                    LocalDate.of(2001,2,3)
            );

            var response = service.update(solicitanteFrete, dadosAtualizar);

            assertEquals("jefferson atualizado", response.nome());
            assertEquals("47 99222929", response.nrTelefone());
            assertEquals(LocalDate.of(2001,2,3), response.dtNascimento());
        }

        @Test
        @DisplayName("Deve lançar quando atualizar solicitante de frete que não existe")
        void teste02() {

            var dadosAtualizar = new DadosAtualizarSolicitanteFreteDTO(
                    "jefferson atualizado",
                    null,
                    LocalDate.of(2001,2,3)
            );

            assertThrows(NaoEncontradoException.class,
                    () -> service.update(null, dadosAtualizar));
        }

    }

    @Nested class FindAll {

        @Test
        @DisplayName("Deve listar solicitantes de fretes com sucesso")
        void teste01() {

            Page<SolicitanteFrete> page = new PageImpl<>(List.of(solicitanteFrete));

            when(solicitanteFreteRepository.findAll(any(PageRequest.class))).thenReturn(page);

            Page<DadosResponseSolicitanteFreteDTO> result = service.findAll(PageRequest.of(0, 10));

            assertEquals(1, result.getTotalElements());
            assertEquals("jefersson", result.getContent().get(0).nome());
        }
    }

    @Nested class findByUserId {

        @Test
        @DisplayName("Deve devolver o solicitante de frete pelo id do usuario com sucesso")
        void teste01() {

            var response = new DadosResponseSolicitanteFreteDTO(
                    solicitanteFrete.getId(),
                    solicitanteFrete.getNome(),
                    solicitanteFrete.getCpfOuCnpj(),
                    solicitanteFrete.getNrTelefone(),
                    solicitanteFrete.getDtNascimento()
            );

            assertEquals("jefersson", response.nome());
            assertEquals("47 99222929", response.nrTelefone());
            assertEquals(LocalDate.of(2000,10,8), response.dtNascimento());

        }

        @Test
        @DisplayName("Deve lançar exceção quando consultar solicitante de frete inexistente")
        void teste02() {

            when(solicitanteFreteRepository.findByUsuario_Id(99L))
                    .thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> service.findByUserId(99L));

        }
    }

    @Nested class Delete {

        @Test
        @DisplayName("Deve deletar solicitante de frete com sucesso")
        void teste01() {

            when(freteRepository.findByCriador_Id(1L))
                    .thenReturn(null);

            service.delete(solicitanteFrete);

            verify(solicitanteFreteRepository).delete(solicitanteFrete);
        }

        @Test
        @DisplayName("Deve lançar exceção quando deletar solicitante de frete inexistente")
        void teste02() {

            assertThrows(NaoEncontradoException.class,
                    () -> service.delete(null));
        }

        @Test
        @DisplayName("Deve lançar exceção quando deletar solicitante de frete e houver fretes aceitos por motoboys")
        void teste03() {

            var motoboy = new Motoboy();
            var frete = new Frete();
            frete.setMotoboy(motoboy);
            frete.setStatus(StatusFrete.ACEITO);
            frete.setCriador(solicitanteFrete);

            when(freteRepository.findByCriador_Id(1L)).thenReturn(frete);

            assertThrows(NaoPodeSerDeletadoException.class,
                    () -> service.delete(solicitanteFrete));
        }

        @Test
        @DisplayName("Deve deletar solicitante de frete com sucesso quando status do frete for diferente de aceito")
        void teste04() {

            var frete = new Frete();
            frete.setStatus(StatusFrete.PENDENTE);

            when(freteRepository.findByCriador_Id(1L)).thenReturn(frete);
            service.delete(solicitanteFrete);

            verify(solicitanteFreteRepository).delete(solicitanteFrete);
        }
    }
}