package com.martendal.moto_frete_api.service;

import com.martendal.moto_frete_api.dto.frete.DadosInserirFreteDTO;
import com.martendal.moto_frete_api.dto.frete.DadosResponseFreteDTO;
import com.martendal.moto_frete_api.dto.motoboy.DadosAtualizarLocalizacaoMotoboyDTO;
import com.martendal.moto_frete_api.dto.motoboy.DadosCadastroMotoboyDTO;
import com.martendal.moto_frete_api.dto.rota.RotaResumoDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosCadastroSolicitanteFreteDTO;
import com.martendal.moto_frete_api.entity.Motoboy;
import com.martendal.moto_frete_api.entity.SolicitanteFrete;
import com.martendal.moto_frete_api.entity.frete.Frete;
import com.martendal.moto_frete_api.entity.frete.StatusFrete;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.exception.entities.NaoEncontradoException;
import com.martendal.moto_frete_api.exception.entities.NaoPodeSerDeletadoException;
import com.martendal.moto_frete_api.exception.entities.frete.*;
import com.martendal.moto_frete_api.exception.entities.motoboy.LocalizacaoMotoboyNaoInformadaException;
import com.martendal.moto_frete_api.repository.FreteRepository;
import com.martendal.moto_frete_api.repository.MotoboyRepository;
import com.martendal.moto_frete_api.repository.SolicitanteFreteRepository;
import com.martendal.moto_frete_api.repository.UsuarioRepository;
import com.martendal.moto_frete_api.service.rotas.util.ExtraidorResumoRota;
import com.martendal.moto_frete_api.service.rotas.util.RotaOrdenacao;
import com.martendal.moto_frete_api.service.rotas.RotaService;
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
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FreteServiceTest {

    @InjectMocks private FreteService freteService;

    @Mock private FreteRepository freteRepository;

    @Mock private UsuarioRepository usuarioRepository;

    @Mock private SolicitanteFreteRepository solicitanteFreteRepository;

    @Mock private MotoboyRepository motoboyRepository;

    @Mock private RotaService rotaService;

    @Mock private RotaOrdenacao rotaOrdenacao;

    @Mock private ExtraidorResumoRota resumoRota;

    private Motoboy motoboy;
    private SolicitanteFrete solicitanteFrete;
    private Usuario usuario;
    private Frete frete;
    DadosInserirFreteDTO dadosInserirFrete;
    double[] coordenadasOrigem;
    double[] coordenadasDestino;
    List<double[]> coordenadas = new ArrayList<>();
    RotaResumoDTO dadosResumo;

    @BeforeEach
    void setup() {

        usuario = new Usuario();
        frete = new Frete();
        motoboy = new Motoboy();
        motoboy.setLatitude(10.0);
        motoboy.setLongitude(20.0);
        solicitanteFrete = new SolicitanteFrete();
        solicitanteFrete.setNome("Jose");

        dadosInserirFrete = new DadosInserirFreteDTO(
                1L,
                "Rua a",
                "Rua b",
                "Descrição"
        );

        frete.setCriador(solicitanteFrete);
        frete.setMotoboy(motoboy);
        frete.setStatus(StatusFrete.PENDENTE);

        frete.setOrigemEndereco(dadosInserirFrete.origem());
        frete.setDestinoEndereco(dadosInserirFrete.destino());
        frete.setOrigemLat(0.0);
        frete.setOrigemLng(0.0);
        frete.setDestinoLat(0.0);
        frete.setDestinoLng(0.0);
        frete.setDescricao("descrição");

        coordenadasOrigem = new double[] {0.0, 0.0};
        coordenadasDestino = new double[] {0.0, 0.0};

        coordenadas.add(coordenadasOrigem);
        coordenadas.add(coordenadasDestino);

        dadosResumo = new RotaResumoDTO (
                10.0,
                10.0,
                null
        );

    }

    @Nested class Insert {

        @Test
        @DisplayName("Deve inserir frete com sucesso")
        void teste01() {

            when(freteRepository.hasFiveOrMoreFretesCriador(dadosInserirFrete.criadorId()))
                    .thenReturn(false);

            when(solicitanteFreteRepository.findById(dadosInserirFrete.criadorId()))
                    .thenReturn(Optional.of(solicitanteFrete));

            when(rotaService.gerarCoordenadas(dadosInserirFrete.origem()))
                    .thenReturn(coordenadasOrigem);

            when(rotaService.gerarCoordenadas(dadosInserirFrete.destino()))
                    .thenReturn(coordenadasDestino);

            when(resumoRota.extrairResumoRota(rotaService.calcularRota(coordenadas)))
                    .thenReturn(dadosResumo);

            when(freteRepository.existsByCriadorAndRota(
                    dadosInserirFrete.criadorId(),
                    0.0,
                    0.0,
                    0.0,
                    0.0))
                    .thenReturn(false);

            var dadosResponse = freteService.insert(dadosInserirFrete);

            assertNotNull(dadosResponse);
            verify(freteRepository).save(any());
        }

        @Test
        @DisplayName("Deve lançar exceção quando inserir mais de cinco fretes")
        void teste02() {
            when(freteRepository.hasFiveOrMoreFretesCriador(dadosInserirFrete.criadorId()))
                    .thenReturn(true);

            assertThrows(LimiteDeFretesException.class,
                    () -> freteService.insert(dadosInserirFrete));
        }

        @Test
        @DisplayName("Deve lançar exceção quando usuário não existe")
        void teste03() {

            when(freteRepository.hasFiveOrMoreFretesCriador(dadosInserirFrete.criadorId()))
                    .thenReturn(false);

            when(solicitanteFreteRepository.findById(dadosInserirFrete.criadorId()))
                    .thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> freteService.insert(dadosInserirFrete));

        }

        @Test
        @DisplayName("Deve lançar exceção quando origem ou destino em branco")
        void teste04() {

            var dadosInserirFreteInvalido = new DadosInserirFreteDTO(
                    1L,
                    "",
                    "Rua b",
                    "Descrição"
            );

            when(freteRepository.hasFiveOrMoreFretesCriador(dadosInserirFrete.criadorId()))
                    .thenReturn(false);

            when(solicitanteFreteRepository.findById(dadosInserirFrete.criadorId()))
                    .thenReturn(Optional.of(solicitanteFrete));

            assertThrows(DadosOrigemOuDestinoNaoPodeInvalidosException.class,
                    () -> freteService.insert(dadosInserirFreteInvalido));

        }

        @Test
        @DisplayName("Deve lançar exceção quando frete ja existe para a essas localidades")
        void teste05() {

            when(freteRepository.hasFiveOrMoreFretesCriador(dadosInserirFrete.criadorId()))
                    .thenReturn(false);

            when(solicitanteFreteRepository.findById(dadosInserirFrete.criadorId()))
                    .thenReturn(Optional.of(solicitanteFrete));

            when(rotaService.gerarCoordenadas(dadosInserirFrete.origem()))
                    .thenReturn(coordenadasOrigem);

            when(rotaService.gerarCoordenadas(dadosInserirFrete.destino()))
                    .thenReturn(coordenadasDestino);

            when(freteRepository.existsByCriadorAndRota(
                    dadosInserirFrete.criadorId(),
                    0.0,
                    0.0,
                    0.0,
                    0.0))
                    .thenReturn(true);

            assertThrows(FreteJaSolicitadoParaEssasLocalidadesException.class,
                    () -> freteService.insert(dadosInserirFrete));
        }

    }

    @Nested class FindAllPending {

        @Test
        @DisplayName("teste01 - Deve listar fretes pendentes")
        void teste01() {
            when(motoboyRepository.findById(1L)).thenReturn(Optional.of(motoboy));
            when(freteRepository.findAllNearbyFreightsByRadius(any(), any(), any(), any(), anyDouble()))
                    .thenReturn(new PageImpl<>(List.of(frete)));

            Page<?> result = freteService.findAllPending(PageRequest.of(0, 10), 1L);

            assertEquals(1, result.getTotalElements());
        }

        @Test
        @DisplayName("teste02 - Deve lançar exceção se motoboy não existir")
        void teste02() {
            when(motoboyRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> freteService.findAllPending(PageRequest.of(0, 10), 1L));
        }
    }

    @Nested class FindAllByStatusAndUser {

        @Test
        @DisplayName("teste01 - Motoboy com sucesso")
        void teste01() {
            usuario.setRole(RoleUsuario.MOTOBOY);

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(motoboyRepository.findByUsuario_Id(1L)).thenReturn(Optional.of(motoboy));
            when(freteRepository.findByStatusAndMotoboyId(any(), any(), any()))
                    .thenReturn(new PageImpl<>(List.of(frete)));

            Page<?> page = freteService.findAllByStatusAndUserId(
                    PageRequest.of(0, 10), StatusFrete.PENDENTE, 1L);

            assertEquals(1, page.getTotalElements());
        }

        @Test
        @DisplayName("teste02 - Solicitante com sucesso")
        void teste02() {
            usuario.setRole(RoleUsuario.SOLICITANTE_FRETE);

            when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
            when(solicitanteFreteRepository.findByUsuario_Id(1L))
                    .thenReturn(Optional.of(solicitanteFrete));
            when(freteRepository.findByStatusAndCriadorId(any(), any(), any()))
                    .thenReturn(new PageImpl<>(List.of(frete)));

            Page<?> page = freteService.findAllByStatusAndUserId(
                    PageRequest.of(0, 10), StatusFrete.PENDENTE, 1L);

            assertEquals(1, page.getTotalElements());
        }

        @Test
        @DisplayName("teste03 - Deve lançar exceção se usuário não existir")
        void teste03() {
            when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> freteService.findAllByStatusAndUserId(
                            PageRequest.of(0, 10), StatusFrete.PENDENTE, 1L));
        }
    }

    @Nested class Delete {

        @Test
        @DisplayName("teste01 - Deve deletar frete")
        void teste01() {
            when(freteRepository.findById(1L)).thenReturn(Optional.of(frete));

            freteService.delete(1L);

            verify(freteRepository).delete(frete);
        }

        @Test
        @DisplayName("teste02 - Não deve deletar frete aceito")
        void teste02() {
            frete.setStatus(StatusFrete.ACEITO);
            when(freteRepository.findById(1L)).thenReturn(Optional.of(frete));

            assertThrows(NaoPodeSerDeletadoException.class,
                    () -> freteService.delete(1L));
        }

        @Test
        @DisplayName("teste03 - Deve lançar exceção se frete não existir")
        void teste03() {
            when(freteRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> freteService.delete(1L));
        }
    }

    @Nested class Accept {

        @Test
        @DisplayName("Deve aceitar frete com sucesso")
        void teste01() {
            when(freteRepository.hasFiveOrMoreFretesMotoboy(1L)).thenReturn(false);
            when(freteRepository.findById(1L)).thenReturn(Optional.of(frete));
            when(motoboyRepository.findById(1L)).thenReturn(Optional.of(motoboy));

            DadosResponseFreteDTO dto = freteService.accept(1L, 1L);

            assertEquals(StatusFrete.ACEITO, dto.status());
        }

        @Test
        @DisplayName("Deve lançar exceção quando motoboy tentar aceitar mais de cinco fretes")
        void teste02() {

            when(freteRepository.hasFiveOrMoreFretesMotoboy(1L)).thenReturn(true);

            assertThrows(LimiteDeFretesException.class,
                    () -> freteService.accept(1L, 1L));
        }

        @Test
        @DisplayName("Deve lançar exceção quando não encontrar frete")
        void teste03() {

            when(freteRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> freteService.accept(1L, 1L));
        }

        @Test
        @DisplayName("Deve lançar exceção quando não encontrar motoboy")
        void teste04() {

            when(freteRepository.findById(1L)).thenReturn(Optional.of(frete));
            when(motoboyRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> freteService.accept(1L, 1L));
        }

        @Test
        @DisplayName("Deve lançar exceção quando não infomado localização do motoboy")
        void teste05() {

            var motoboyInvalido = new Motoboy();

            when(freteRepository.findById(1L)).thenReturn(Optional.of(frete));
            when(motoboyRepository.findById(1L)).thenReturn(Optional.of(motoboyInvalido));

            assertThrows(LocalizacaoMotoboyNaoInformadaException.class,
                    () -> freteService.accept(1L, 1L));
        }

        @Test
        @DisplayName("Deve lançar exceção quando frete não estiver disponivel")
        void teste06() {

            when(freteRepository.findById(1L)).thenReturn(Optional.of(frete));
            when(motoboyRepository.findById(1L)).thenReturn(Optional.of(motoboy));
            motoboy.setLongitude(1.0);
            motoboy.setLongitude(1.0);
            frete.setStatus(StatusFrete.ACEITO);

            assertThrows(FreteNaoDisponivelException.class,
                    () -> freteService.accept(1L, 1L));
        }
    }

    @Nested class Conclude {

        @Test
        @DisplayName("Deve concluir frete com sucesso")
        void teste01() {
            frete.setStatus(StatusFrete.ACEITO);

            when(freteRepository.findById(1L)).thenReturn(Optional.of(frete));

            DadosResponseFreteDTO response = freteService.conclude(1L);

            assertEquals(StatusFrete.CONCLUIDO, response.status());
        }

        @Test
        @DisplayName("Deve lançar exceção quando frete não for encontrado")
        void teste02() {
            frete.setStatus(StatusFrete.ACEITO);

            when(freteRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> freteService.conclude(1L));
        }

        @Test
        @DisplayName("Deve lançar execeção quando concluir frete inválido")
        void teste03() {
            frete.setStatus(StatusFrete.PENDENTE);

            when(freteRepository.findById(1L)).thenReturn(Optional.of(frete));

            assertThrows(FreteNaoPodeSerConcluidoException.class,
                    () -> freteService.conclude(1L));
        }
    }

    @Nested class MostrarRota {

        @Test
        @DisplayName("Deve lançar exceção quando motoboy não for encontrado")
        void teste01() {

            when(motoboyRepository.findById(1L)).thenReturn(Optional.empty());

            assertThrows(NaoEncontradoException.class,
                    () -> freteService.getRota(1L));
        }

    }
}