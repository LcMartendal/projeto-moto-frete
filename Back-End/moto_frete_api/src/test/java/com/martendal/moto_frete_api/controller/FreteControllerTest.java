package com.martendal.moto_frete_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.martendal.moto_frete_api.entity.frete.StatusFrete;
import com.martendal.moto_frete_api.exception.entities.NaoEncontradoException;
import com.martendal.moto_frete_api.exception.entities.frete.FreteNaoDisponivelException;
import com.martendal.moto_frete_api.exception.entities.frete.FreteNaoPodeSerConcluidoException;
import com.martendal.moto_frete_api.infra.config.TestSecurityConfigurations;
import com.martendal.moto_frete_api.dto.frete.DadosInserirFreteDTO;
import com.martendal.moto_frete_api.dto.frete.DadosResponseFreteDTO;
import com.martendal.moto_frete_api.infra.security.SecurityFilter;
import com.martendal.moto_frete_api.service.FreteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = FreteController.class,
        excludeFilters = {
                @ComponentScan.Filter(
                        type = FilterType.ASSIGNABLE_TYPE,
                        classes = SecurityFilter.class
                )
        }
)
@Import(TestSecurityConfigurations.class)
@ActiveProfiles("test")
class FreteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private FreteService service;

    private DadosInserirFreteDTO dadosFrete;
    private DadosResponseFreteDTO dadosResponse;

    @BeforeEach
    void setup() {
        dadosFrete = new DadosInserirFreteDTO(
                1L,
                "Rua A",
                "Rua B",
                "Descrição"
        );

        dadosResponse = new DadosResponseFreteDTO(
                1L,
                "Usuario",
                "Motoboy",
                "Rua A",
                "Rua B",
                10.0,
                25.0,
                "Descrição",
                LocalDate.now(),
                StatusFrete.PENDENTE
        );
    }

    @Nested
    class Inserir {

        @Test
        @DisplayName("Deve inserir frete com sucesso")
        void sucesso() throws Exception {
            when(service.insert(any())).thenReturn(dadosResponse);

            mockMvc.perform(post("/fretes/inserir")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dadosFrete)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message").value("Frete inserido com sucesso!"))
                    .andExpect(jsonPath("$.data.id").value(1L));
        }

        @Test
        @DisplayName("Deve retornar 400 com DTO inválido")
        void dtoInvalido() throws Exception {
            var invalido = new DadosInserirFreteDTO(null, "", "", "");

            mockMvc.perform(post("/fretes/inserir")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalido)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Deve retornar erro de validação com campos inválidos")
        void erroValidacao() throws Exception {
            var invalido = new DadosInserirFreteDTO(null, "", "", "");

            mockMvc.perform(post("/fretes/inserir")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(invalido)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Erro de validação"))
                    .andExpect(jsonPath("$.statusCode").value(400))
                    .andExpect(jsonPath("$.invalidFields").isArray());
        }
    }

    @Nested
    class FretesPendentes {

        @Test
        @DisplayName("Deve listar fretes pendentes")
        void sucesso() throws Exception {
            Page<DadosResponseFreteDTO> page =
                    new PageImpl<>(List.of(dadosResponse));

            when(service.findAllPending(any(Pageable.class), eq(1L)))
                    .thenReturn(page);

            mockMvc.perform(get("/fretes/pendentes/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.content[0].id").value(1L));
        }

        @Test
        @DisplayName("Deve retornar lista vazia")
        void listaVazia() throws Exception {
            when(service.findAllPending(any(Pageable.class), eq(1L)))
                    .thenReturn(Page.empty());

            mockMvc.perform(get("/fretes/pendentes/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.content").isEmpty());
        }
    }

    @Nested
    class FretesPorStatus {

        @Test
        @DisplayName("Deve listar fretes por status")
        void sucesso() throws Exception {
            Page<DadosResponseFreteDTO> page =
                    new PageImpl<>(List.of(dadosResponse));

            when(service.findAllByStatusAndUserId(
                    any(Pageable.class),
                    eq(StatusFrete.PENDENTE),
                    eq(1L)))
                    .thenReturn(page);

            mockMvc.perform(get("/fretes/PENDENTE/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.content[0].id").value(1L));
        }

    }

    @Nested
    class Excluir {

        @Test
        @DisplayName("Deve excluir frete")
        void sucesso() throws Exception {
            mockMvc.perform(delete("/fretes/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message").value("Frete deletado com sucesso!"));
        }

        @Test
        @DisplayName("Deve retornar 404 ao excluir frete inexistente")
        void naoEncontrado() throws Exception {
            doThrow(new NaoEncontradoException("Frete não encontrado"))
                    .when(service).delete(99L);

            mockMvc.perform(delete("/fretes/99"))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class Aceitar {

        @Test
        @DisplayName("Deve aceitar frete")
        void sucesso() throws Exception {
            when(service.accept(1L, 2L)).thenReturn(dadosResponse);

            mockMvc.perform(put("/fretes/1/aceitar/2"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(1L));
        }

        @Test
        @DisplayName("Deve retornar erro ao aceitar frete já aceito")
        void conflito() throws Exception {
            when(service.accept(anyLong(), anyLong()))
                    .thenThrow(new FreteNaoDisponivelException("Frete já aceito"));

            mockMvc.perform(put("/fretes/1/aceitar/2"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class Concluir {

        @Test
        @DisplayName("Deve concluir frete")
        void sucesso() throws Exception {
            when(service.conclude(1L)).thenReturn(dadosResponse);

            mockMvc.perform(put("/fretes/concluir/1"))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("Deve retornar erro ao concluir frete não aceito")
        void erroNegocio() throws Exception {
            when(service.conclude(1L))
                    .thenThrow(new FreteNaoPodeSerConcluidoException("Frete não pode ser concluído"));

            mockMvc.perform(put("/fretes/concluir/1"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class Rota {

        @Test
        @DisplayName("Deve retornar rota")
        void sucesso() throws Exception {
            when(service.getRota(1L)).thenReturn(List.of());

            mockMvc.perform(get("/fretes/rota/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data").isArray());
        }

        @Test
        @DisplayName("Deve retornar erro se motoboy não existir")
        void motoboyInexistente() throws Exception {
            when(service.getRota(99L))
                    .thenThrow(new NaoEncontradoException("Motoboy não encontrado"));

            mockMvc.perform(get("/fretes/rota/99"))
                    .andExpect(status().isNotFound());
        }
    }
}
