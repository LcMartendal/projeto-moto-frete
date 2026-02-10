package com.martendal.moto_frete_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosAtualizarSolicitanteFreteDTO;
import com.martendal.moto_frete_api.dto.solicitanteFrete.DadosResponseSolicitanteFreteDTO;
import com.martendal.moto_frete_api.dto.usuario.*;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.exception.entities.NaoEncontradoException;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.data.domain.PageRequest.of;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = UsuarioController.class,
        excludeFilters = {
                @ComponentScan.Filter(
                        type = FilterType.ASSIGNABLE_TYPE,
                        classes = SecurityFilter.class
                )
        }
)
@Import(TestSecurityConfigurations.class)
@ActiveProfiles("test")
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UsuarioService usuarioService;

    private DadosAtualizarUsuarioDTO atualizarDTO;
    private DadosResponseUsuarioDTO responseDTO;

    @BeforeEach
    void setup() {
        atualizarDTO = new DadosAtualizarUsuarioDTO(
                "usuarioAtualizado@mail.com",
                "senha321",
                null,
                new DadosAtualizarSolicitanteFreteDTO(
                        null,
                        null,
                        null
                )
        );

        responseDTO = new DadosResponseUsuarioDTO(
                1L,
                "usuario1@mail.com",
                RoleUsuario.SOLICITANTE_FRETE,
                null,
                new DadosResponseSolicitanteFreteDTO(
                        1L,
                        "joao",
                        "59629292292",
                        "47 29592258",
                        LocalDate.of(2002,10,03)
                )
        );
    }


    @Nested
    class Atualizar {

        @Test
        @DisplayName("teste01 - Deve atualizar usuário com sucesso")
        void teste01() throws Exception {
            when(usuarioService.update(eq(1L), any(DadosAtualizarUsuarioDTO.class)))
                    .thenReturn(responseDTO);

            mockMvc.perform(put("/usuarios/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(atualizarDTO)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Usuário atualizado com sucesso!"))
                    .andExpect(jsonPath("$.data.id").value(1L));
        }

        @Test
        @DisplayName("teste02 - Deve retornar 400 ao atualizar com email inválido")
        void teste02() throws Exception {

            var dadosInvalidos =
                    new DadosAtualizarUsuarioDTO("email-invalido", "senha321", null, null);

            mockMvc.perform(put("/usuarios/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dadosInvalidos)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("teste03 - Deve retornar erro de validação via ControllerAdvice")
        void teste03() throws Exception {

            var dadosInvalidos =
                    new DadosAtualizarUsuarioDTO("email-invalido", "senha321", null, null);

            mockMvc.perform(put("/usuarios/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(dadosInvalidos)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("Erro de validação"))
                    .andExpect(jsonPath("$.statusCode").value(400))
                    .andExpect(jsonPath("$.timestamp").exists())
                    .andExpect(jsonPath("$.invalidFields").isArray())
                    .andExpect(jsonPath("$.invalidFields.length()").value(1))
                    .andExpect(jsonPath("$.invalidFields[*].field").isNotEmpty())
                    .andExpect(jsonPath("$.invalidFields[*].message").isNotEmpty());
        }

        @Test
        @DisplayName("teste04 - Deve retornar 404 ao atualizar usuário inexistente")
        void teste04() throws Exception {

            doThrow(new NaoEncontradoException("Usuário não encontrado"))
                    .when(usuarioService).update(eq(99L), any());

            mockMvc.perform(put("/usuarios/99")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(atualizarDTO)))
                    .andExpect(status().isNotFound());
        }
    }


    @Nested
    class Me {

        @Test
        @DisplayName("teste01 - Deve retornar usuário autenticado com sucesso")
        void teste01() throws Exception {

            Usuario usuario = new Usuario();
            usuario.setId(1L);

            when(usuarioService.getAuthenticatedUser(any(Usuario.class)))
                    .thenReturn(responseDTO);

            mockMvc.perform(get("/usuarios/me"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Usuário listado com sucesso!"));
        }

        @Test
        @DisplayName("teste02 - Deve retornar erro se usuário não estiver autenticado")
        void teste02() throws Exception {

            doThrow(new UsernameNotFoundException("Usuário não autenticado"))
                    .when(usuarioService).getAuthenticatedUser(any());

            mockMvc.perform(get("/usuarios/me"))
                    .andExpect(status().isNotFound());
        }
    }


    @Nested
    class BuscarPorLogin {

        @Test
        @DisplayName("teste01 - Deve buscar usuário por login com sucesso")
        void teste01() throws Exception {

            when(usuarioService.findByLogin("usuario1@mail.com"))
                    .thenReturn(responseDTO);

            mockMvc.perform(get("/usuarios/usuario1@mail.com"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.id").value(1L));
        }

        @Test
        @DisplayName("teste02 - Deve retornar 404 ao buscar login inexistente")
        void teste02() throws Exception {

            when(usuarioService.findByLogin("inexistente@mail.com"))
                    .thenThrow(new NaoEncontradoException("Usuário não encontrado"));

            mockMvc.perform(get("/usuarios/inexistente@mail.com"))
                    .andExpect(status().isNotFound());
        }
    }


    @Nested
    class ListarUsuarios {

        @Test
        @DisplayName("teste01 - Deve listar usuários com sucesso")
        void teste01() throws Exception {

            Page<DadosResponseUsuarioDTO> page =
                    new PageImpl<>(List.of(responseDTO));

            when(usuarioService.findAll(of(0, 10))).thenReturn(page);

            mockMvc.perform(get("/usuarios")
                            .param("page", "0")
                            .param("size", "10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Usuários listados com sucesso!"))
                    .andExpect(jsonPath("$.data.content[0].id").value(1L));
        }

        @Test
        @DisplayName("teste02 - Deve retornar lista vazia")
        void teste02() throws Exception {

            when(usuarioService.findAll(any()))
                    .thenReturn(Page.empty());

            mockMvc.perform(get("/usuarios"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.content").isEmpty());
        }
    }


    @Nested
    class DeletarUsuario {

        @Test
        @DisplayName("teste01 - Deve deletar usuário com sucesso")
        void teste01() throws Exception {

            mockMvc.perform(delete("/usuarios/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Usuário deletado com sucesso!"));
        }

        @Test
        @DisplayName("teste02 - Deve retornar 404 ao deletar usuário inexistente")
        void teste02() throws Exception {

            doThrow(new NaoEncontradoException("Usuário não encontrado"))
                    .when(usuarioService).delete(99L);

            mockMvc.perform(delete("/usuarios/99"))
                    .andExpect(status().isNotFound());
        }
    }
}
