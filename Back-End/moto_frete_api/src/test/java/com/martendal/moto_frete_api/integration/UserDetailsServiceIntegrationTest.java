package com.martendal.moto_frete_api.integration;

import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Transactional
class UserDetailsServiceIntegrationTest {

//    @Autowired
//    UserDetailsService service;
//
//    @Autowired
//    UsuarioRepository repository;
//
//    @Test
//    void deveCarregarUsuarioPorLogin() {
//        var usuario = new Usuario(
//                "teste@email.com",
//                "senha",
//                RoleUsuario.SOLICITANTE_FRETE
//        );
//        repository.save(usuario);
//
//        UserDetails userDetails =
//                service.loadUserByUsername("teste@email.com");
//
//        assertEquals("teste@email.com", userDetails.getUsername());
//    }
}
