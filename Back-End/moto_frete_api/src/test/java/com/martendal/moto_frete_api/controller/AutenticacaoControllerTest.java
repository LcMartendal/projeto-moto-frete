package com.martendal.moto_frete_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.martendal.moto_frete_api.dto.motoboy.DadosCadastroMotoboyDTO;
import com.martendal.moto_frete_api.dto.motoboy.DadosLocalizacaoMotoboyDTO;
import com.martendal.moto_frete_api.dto.motoboy.DadosResponseMotoboyDTO;
import com.martendal.moto_frete_api.dto.usuario.DadosLoginUsuarioDTO;
import com.martendal.moto_frete_api.dto.usuario.DadosRegistroUsuarioDTO;
import com.martendal.moto_frete_api.dto.usuario.DadosResponseUsuarioDTO;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.infra.config.TestSecurityConfigurations;
import com.martendal.moto_frete_api.infra.security.SecurityFilter;
import com.martendal.moto_frete_api.service.UsuarioService;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = AutenticacaoController.class,
        excludeFilters = {
                @ComponentScan.Filter(
                        type = FilterType.ASSIGNABLE_TYPE,
                        classes = SecurityFilter.class
                )
        }
)
@Import(TestSecurityConfigurations.class)
@ActiveProfiles("test")
class AutenticacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioService usuarioService;

    private DadosRegistroUsuarioDTO registrarDTO;
    private DadosLoginUsuarioDTO loginDTO;
    private DadosResponseUsuarioDTO responseDTO;

    @BeforeEach
    void setup() {
        registrarDTO = new DadosRegistroUsuarioDTO(
                "usuario01@mail.com",
                "senha123",
                "ADMIN",
                new DadosCadastroMotoboyDTO(
                        "joao",
                        "52998224725",
                        "47 29292",
                        LocalDate.of(2001,03,5),
                        "Cg 160",
                        "29ceEn",
                        "2015"

                ),
                null
        );

        loginDTO = new DadosLoginUsuarioDTO(
                "usuario@email.com",
                "senha123"
        );

        responseDTO = new DadosResponseUsuarioDTO(
                1L,
                "usuario01@mail.com",
                RoleUsuario.MOTOBOY,
                new DadosResponseMotoboyDTO(
                        1L,
                        "joao",
                        "52998224725",
                        "47 29292",
                        LocalDate.of(2001,03,5),
                        "Cg 160",
                        "29ceEn",
                        2015,
                        null
                ),
                null
        );

    }

    @Nested class RegistarUsuario {

        @Test
        @DisplayName("Deve registrar usuário com sucesso")
        void teste01() throws Exception {
            when(usuarioService.register(any(DadosRegistroUsuarioDTO.class))).thenReturn(responseDTO);

            mockMvc.perform(post("/auth/registro")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(registrarDTO)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.message").value("Usuário registrado com sucesso!"))
                    .andExpect(jsonPath("$.data.id").value(1L));
        }

        @Test
        @DisplayName("Deve retornar 400 ao tentar registrar com dados inválidos")
        void teste02() throws Exception {

            DadosRegistroUsuarioDTO dtoInvalido = new DadosRegistroUsuarioDTO(
                    "email-invalido",
                    "",
                    "",
                    null,
                    null
            );

            mockMvc.perform(post("/auth/registro")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dtoInvalido)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Deve acionar ControllerAdvice e retornar erro de validação")
        void teste03() throws Exception {

            var dtoInvalido = new DadosRegistroUsuarioDTO(
                    "email-invalido",
                    "",
                    "",
                    null,
            null
            );

            mockMvc.perform(post("/auth/registro")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dtoInvalido)))
                    .andExpect(status().isBadRequest())

                    .andExpect(jsonPath("$.message").value("Erro de validação"))
                    .andExpect(jsonPath("$.statusCode").value(400))
                    .andExpect(jsonPath("$.timestamp").exists())

                    .andExpect(jsonPath("$.invalidFields").isArray())
                    .andExpect(jsonPath("$.invalidFields.length()").value(3))
                    .andExpect(jsonPath("$.invalidFields[*].field").isNotEmpty())
                    .andExpect(jsonPath("$.invalidFields[*].message").isNotEmpty());
        }

    }

    @Nested class Login {

        @Test
        @DisplayName("Deve realizar login com sucesso")
        void teste01() throws Exception {

            when(usuarioService.login(any(DadosLoginUsuarioDTO.class)))
                    .thenReturn("token-jwt-123");

            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginDTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Login bem sucessedido!"))
                    .andExpect(jsonPath("$.token")
                            .value("token-jwt-123"));
        }

        @Test
        @DisplayName("Deve retornar 400 ao tentar login com dados inválidos")
        void teste02() throws Exception {

            var dtoInvalido = new DadosLoginUsuarioDTO(
                    "",
                    ""
            );

            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dtoInvalido)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Deve acionar ControllerAdvice e retornar erro de validação")
        void teste03() throws Exception {

            var dtoInvalido = new DadosLoginUsuarioDTO(
                    "",
                    ""
            );

            mockMvc.perform(post("/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dtoInvalido)))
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

}