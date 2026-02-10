package com.martendal.moto_frete_api.service;

import com.martendal.moto_frete_api.dto.motoboy.*;
import com.martendal.moto_frete_api.entity.Motoboy;
import com.martendal.moto_frete_api.entity.frete.Frete;
import com.martendal.moto_frete_api.entity.frete.StatusFrete;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.exception.entities.*;
import com.martendal.moto_frete_api.exception.entities.frete.FreteNaoPodeSerConcluidoException;
import com.martendal.moto_frete_api.exception.entities.motoboy.DadosVeiculoInvalidosException;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MotoboyServiceTest {

    @InjectMocks private MotoboyService service;

    @Mock private MotoboyRepository motoboyRepository;

    @Mock private UsuarioRepository usuarioRepository;

    @Mock private FreteRepository freteRepository;

    @Mock private SolicitanteFreteRepository solicitanteFreteRepository;

    private Usuario usuario;
    private Motoboy motoboy;
    DadosCadastroMotoboyDTO dadosMotoboy;

    @BeforeEach
    void setup() {

        usuario = new Usuario("jose@email.com", "123456", RoleUsuario.MOTOBOY);
        usuario.setId(1L);

        dadosMotoboy = new DadosCadastroMotoboyDTO(
                "jose",
                "12345678909",
                "123456789",
                LocalDate.of(2000,10,8),
                "honda cg 160",
                "ya5sxx",
                "2020"
        );

        motoboy = new Motoboy(dadosMotoboy, usuario);

        motoboy.setId(1L);
        motoboy.setLatitude(0.0);
        motoboy.setLongitude(0.0);

    }

    @Nested class Insert {

        @Test
        @DisplayName("Deve cadatrar motoboy com sucesso")
        void teste01() {

            var dto = new DadosCadastroMotoboyDTO(
                    "jose",
                    "123456789",
                    "123456789",
                    LocalDate.of(2001,8,10),
                    "honda xre 300",
                    "kkd84s",
                    "2023"
            );

            DadosResponseMotoboyDTO response = service.insert(usuario, dto);

            assertNotNull(response);
            assertEquals("jose", response.nome());
            assertEquals("honda xre 300", response.modeloVeiculo());
            assertEquals("kkd84s", response.placaVeiculo());
            assertEquals(2023, response.anoVeiculo());

            verify(motoboyRepository).save(any(Motoboy.class));
        }

        @Test
        @DisplayName("Deve lançar exceção ao cadastrar sem usuario")
        void teste02() {

            var dto = new DadosCadastroMotoboyDTO(
                    "jose",
                    "123456789",
                    "123456789",
                    LocalDate.of(2001,8,10),
                    "honda xre 300",
                    "kkd84s",
                    "2023"
            );

            assertThrows(UsuarioNaoPodeSerNullException.class,
                    () -> service.insert(null, dto));
        }

        @Test
        @DisplayName("Deve lançar exceção ao inserir usuario inexistente")
        void teste03() {

            var dto = new DadosCadastroMotoboyDTO(
                    "jose",
                    "123456789",
                    "123456789",
                    LocalDate.of(2001,8,10),
                    "honda xre 300",
                    "kkd84s",
                    "2023"
            );

            assertThrows(UsuarioNaoPodeSerNullException.class,
                    () -> service.insert(null, dto));
        }

        @Test
        @DisplayName("Deve lançar exceção ao inserir ano do veiculo com ano invalido")
        void teste04() {

            var dto = new DadosCadastroMotoboyDTO(
                    "jose",
                    "123456789",
                    "123456789",
                    LocalDate.of(2001,8,10),
                    "honda xre 300",
                    "kkd84s",
                    "1900"
            );

            assertThrows(DadosVeiculoInvalidosException.class,
                    () -> service.insert(usuario, dto));
        }

        @Test
        @DisplayName("Deve lançar exceção ao inserir motoboy e cpf já está cadastrado no sistema")
        void teste05() {

            var dto = new DadosCadastroMotoboyDTO(
                    "jose",
                    "123456789",
                    "123456789",
                    LocalDate.of(2001,8,10),
                    "honda xre 300",
                    "kkd84s",
                    "2023"
            );

            when(motoboyRepository.existsByCpf(dto.cpf())).thenReturn(true);

            assertThrows(CpfJaCadastradoException.class,
                    () -> service.insert(usuario, dto));
        }

    }

    @Nested class FindAll {
        @Test
        @DisplayName("Deve listar todos motboys com sucesso")
        void teste01() {

            Page<Motoboy> page = new PageImpl<>(List.of(motoboy));

            when(motoboyRepository.findAll(any(PageRequest.class))).thenReturn(page);

            Page<DadosResponseMotoboyDTO> response = service.findAll(PageRequest.of(0, 10));

            assertEquals(1, response.getTotalElements());
            assertEquals("jose", response.getContent().get(0).nome());
        }
    }

    @Nested class Update {

        @Test
        @DisplayName("Deve atualizar todas informações")
        void teste01() {

            //arrange
            var dadosAtualizados = new DadosAtualizarMotoboyDTO(
                    "jose atualizado",
                    "123456789",
                    LocalDate.of(1999, 2, 10),
                    "honda cb 500",
                    "dsd85a",
                    "2024"
            );


            DadosResponseMotoboyDTO response = service.update(motoboy, dadosAtualizados);

            //assert
            assertEquals("jose atualizado", response.nome());
            assertEquals("honda cb 500", response.modeloVeiculo());
            assertEquals("dsd85a", response.placaVeiculo());
            assertEquals(2024, response.anoVeiculo());

            verify(motoboyRepository).save(motoboy);
        }

        @Test
        @DisplayName("Deve atualizar todas informações que foram recebidas")
        void teste02() {

            //arrange
            var dadosAtualizados = new DadosAtualizarMotoboyDTO(
                    null,
                    "123456789",
                    LocalDate.of(1999, 2, 10),
                    "honda cb 500",
                    null,
                    "2024"
            );

            DadosResponseMotoboyDTO response = service.update(motoboy, dadosAtualizados);

            //assert
            assertEquals("jose", response.nome());
            assertEquals("honda cb 500", response.modeloVeiculo());
            assertEquals("ya5sxx", response.placaVeiculo());
            assertEquals(2024, response.anoVeiculo());

            verify(motoboyRepository).save(motoboy);
        }

        @Test
        @DisplayName("Deve lançar exceção ao atualizar ano do veiculo com ano invalido")
        void teste03() {

            var dadosAtualizados01 = new DadosAtualizarMotoboyDTO(
                    null,
                    null,
                    null,
                    null,
                    null,
                    "2028"
            );

            assertThrows(DadosVeiculoInvalidosException.class,
                    () -> service.update(motoboy, dadosAtualizados01));

        }

        @Test
        @DisplayName("Deve lançar exceção se não encontrar usuario")
        void teste04() {

            var dadosAtualizados01 = new DadosAtualizarMotoboyDTO(
                    null,
                    null,
                    null,
                    null,
                    null,
                    "2028"
            );

            assertThrows(NaoEncontradoException.class,
                    () -> service.update(null, dadosAtualizados01));
        }

    }

    @Nested class UpdateLocation {

        @Test
        @DisplayName("Deve atualizar localização do motoboy com sucesso")
        void teste01() {

            DadosAtualizarLocalizacaoMotoboyDTO dto =
                    new DadosAtualizarLocalizacaoMotoboyDTO(-26.9, -49.0);

            when(motoboyRepository.findById(1L))
                    .thenReturn(Optional.of(motoboy));

            DadosResponseLocalizacaoMotoboyDTO response =
                    service.updateLocation(1L, dto);

            assertEquals(-26.9, response.latitude());
            assertEquals(-49.0, response.longitude());

            verify(motoboyRepository).save(motoboy);
        }

        @Test
        @DisplayName("Deve lançar exceção se não encontrar usuario")
        void teste02() {

            var dadosLocalizacao = new DadosAtualizarLocalizacaoMotoboyDTO(-26.9, -49.0);

            when(motoboyRepository.findById(1L))
                    .thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> service.updateLocation(1L, dadosLocalizacao));
        }

    }

    @Nested class Delete {

        @Test
        @DisplayName("Deve deletar motoboy com sucesso")
        void teste01() {

            service.delete(motoboy);
            verify(motoboyRepository).delete(any());

        }

        @Test
        @DisplayName("Deve lançar exceção se motoboy tem fretes a fazer")
        void teste02() {

            when(freteRepository.existsByMotoboy_Id(1L))
                    .thenReturn(true);

            assertThrows(NaoPodeSerDeletadoException.class,
                    () -> service.delete(motoboy));
        }

        @Test
        @DisplayName("Deve lançar exceção se motoboy for nullo")
        void teste03() {

            assertThrows(NaoEncontradoException.class,
                    () -> service.delete(null));
        }
    }

    @Nested class FindByUserId {

        @Test
        @DisplayName("Deve achar motoboy por ID com sucesso")
        void teste01() {

            when(motoboyRepository.findByUsuario_Id(1L))
                    .thenReturn(Optional.of(motoboy));

            var dadosResponse = service.findByUserId(1L);

            assertEquals(dadosMotoboy.nome(), dadosResponse.nome());

            verify(motoboyRepository).findByUsuario_Id(1L);

        }

        @Test
        @DisplayName("Deve lançar exceção quando não achar motoboy por ID de usuário")
        void teste02() {

            when(motoboyRepository.findByUsuario_Id(1L))
                    .thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> service.findByUserId(1L));

        }
    }

    @Nested class GenerateMotoboyMonthlyReport {

        @Test
        @DisplayName("Deve gerar relatorio com sucesso")
        void teste01() {

            Frete frete = new Frete();
            frete.setStatus(StatusFrete.CONCLUIDO);
            frete.setValor(10.0);
            frete.setDistanciaKm(35.0);

            List<Frete> fretes = new ArrayList<>();

            fretes.add(frete);

            when(freteRepository.findAllFreteConcluidoDoMesAtualPorMotoboyId(1L))
                    .thenReturn(fretes);

            var dadosResponse = service.generateMotoboyMonthlyReport(1L);

            assertEquals(10, dadosResponse.ganhos());
            assertEquals(35, dadosResponse.kmsPercorridos());
            assertEquals(1, dadosResponse.totalCorridas());

        }

    }
}