package com.martendal.moto_frete_api.integration;

import com.martendal.moto_frete_api.dto.usuario.DadosRegistroUsuarioDTO;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthIntegrationServiceTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    UsuarioRepository usuarioRepository;

//    @Test
//    void deveAutenticarComSenhaCriptografada() throws Exception {
//
//        var usuario = new Usuario("luiz@email.com", encoder.encode("senha123"), RoleUsuario.SOLICITANTE_FRETE);
//
//        usuarioRepository.save(usuario);
//
//        mockMvc.perform(post("/login")
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content("""
//                    {"login":"luiz@email.com","senha":"senha123"}
//                """))
//                .andExpect(status().isOk());
//    }

}