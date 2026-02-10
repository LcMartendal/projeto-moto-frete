package com.martendal.moto_frete_api.service;

import com.martendal.moto_frete_api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AutenticacaoService implements UserDetailsService {

    @Autowired
    private UsuarioRepository repository;

    @Override
    public UserDetails loadUserByUsername(String login) {

        return repository.findByLogin(login).orElseThrow(
                () -> new UsernameNotFoundException("Usuário não encontrado com login: " + login));
    }

}
