package com.martendal.moto_frete_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.martendal.moto_frete_api.exception.RestControllerAdviceHandler;
import com.martendal.moto_frete_api.exception.entities.NaoEncontradoException;
import com.martendal.moto_frete_api.infra.config.TestSecurityConfigurations;
import com.martendal.moto_frete_api.dto.motoboy.*;
import com.martendal.moto_frete_api.infra.security.SecurityFilter;
import com.martendal.moto_frete_api.service.MotoboyService;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = MotoboyController.class,
        excludeFilters = {
                @ComponentScan.Filter(
                        type = FilterType.ASSIGNABLE_TYPE,
                        classes = SecurityFilter.class
                )
        }
)
@Import({
        TestSecurityConfigurations.class,
        RestControllerAdviceHandler.class
})
@ActiveProfiles("test")
class MotoboyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MotoboyService motoboyService;

    private DadosAtualizarLocalizacaoMotoboyDTO localizacaoDTO;
    private DadosResponseLocalizacaoMotoboyDTO responseLocalizacaoMotoboyDTO;

    @BeforeEach
    void setup() {
        localizacaoDTO = new DadosAtualizarLocalizacaoMotoboyDTO(-26.9, -49.0);

        responseLocalizacaoMotoboyDTO = new DadosResponseLocalizacaoMotoboyDTO(
                1L,
                "usuario motoboy",
                -26.9,
                -49.0
        );
    }

    @Nested
    class AtualizarLocalizacaoMotoboy {

        @Test
        @DisplayName("teste01 - Deve atualizar localização do motoboy com sucesso")
        void teste01() throws Exception {

            when(motoboyService.updateLocation(eq(1L), any(DadosAtualizarLocalizacaoMotoboyDTO.class)))
                    .thenReturn(responseLocalizacaoMotoboyDTO);

            mockMvc.perform(put("/motoboys/localizacao/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(localizacaoDTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Localização do motoboy atualizada com sucesso!"))
                    .andExpect(jsonPath("$.data.id").value(1L));
        }

        @Test
        @DisplayName("teste02 - Deve retornar 400 ao enviar dados inválidos")
        void teste02() throws Exception {

            var dadosInvalidos = new DadosAtualizarLocalizacaoMotoboyDTO(null, null);

            mockMvc.perform(put("/motoboys/localizacao/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dadosInvalidos)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("teste03 - Deve retornar erro detalhado via ControllerAdvice")
        void teste03() throws Exception {

            var dadosInvalidos = new DadosAtualizarLocalizacaoMotoboyDTO(null, null);

            mockMvc.perform(put("/motoboys/localizacao/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dadosInvalidos)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Erro de validação"))
                    .andExpect(jsonPath("$.statusCode").value(400))
                    .andExpect(jsonPath("$.timestamp").exists())
                    .andExpect(jsonPath("$.invalidFields").isArray())
                    .andExpect(jsonPath("$.invalidFields.length()").value(2))
                    .andExpect(jsonPath("$.invalidFields[*].field").isNotEmpty())
                    .andExpect(jsonPath("$.invalidFields[*].message").isNotEmpty());
        }
    }

    @Nested
    @DisplayName("Relatório mensal do motoboy")
    class RelatorioMotoboy {

        @Test
        @DisplayName("teste01 - Deve gerar relatório mensal do motoboy com sucesso")
        void teste01() throws Exception {

            var relatorio = new DadosResponseRelatorioFreteMotoboyDTO(
                    10,
                    1450.75,
                    320.40
            );

            when(motoboyService.generateMotoboyMonthlyReport(1L))
                    .thenReturn(relatorio);

            mockMvc.perform(get("/motoboys/relatorio/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Localização do motoboy atualizada com sucesso!"))
                    .andExpect(jsonPath("$.data.totalCorridas").value(10))
                    .andExpect(jsonPath("$.data.ganhos").value(1450.75))
                    .andExpect(jsonPath("$.data.kmsPercorridos").value(320.40));
        }



        @Test
        @DisplayName("teste02 - Deve retornar 404 quando motoboy não existir")
        void teste02() throws Exception {

            when(motoboyService.generateMotoboyMonthlyReport(99L))
                    .thenThrow(new NaoEncontradoException("Motoboy não encontrado"));

            mockMvc.perform(get("/motoboys/relatorio/99"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Motoboy não encontrado"))
                    .andExpect(jsonPath("$.statusCode").value(404))
                    .andExpect(jsonPath("$.timestamp").exists());
        }

        @Test
        @DisplayName("teste03 - Deve retornar 500 quando ocorrer erro inesperado")
        void teste03() throws Exception {

            when(motoboyService.generateMotoboyMonthlyReport(anyLong()))
                    .thenThrow(new RuntimeException("Erro interno"));

            mockMvc.perform(get("/motoboys/relatorio/1"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.message").value("Erro interno da aplicação. Tente novamente mais tarde ou entre em contato com o time de suporte."))
                    .andExpect(jsonPath("$.statusCode").value(500))
                    .andExpect(jsonPath("$.timestamp").exists());
        }
    }

}
