package com.martendal.moto_frete_api.infra.config;

import com.martendal.moto_frete_api.exception.response.ResponseException;
import com.martendal.moto_frete_api.infra.security.CustomAccessDeniedHandler;
import com.martendal.moto_frete_api.infra.security.CustomAuthenticationEntryPoint;
import com.martendal.moto_frete_api.infra.security.SecurityFilter;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.Date;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfigurations {
    
    @Autowired
    private SecurityFilter securityFilter;

    @Autowired
    private CustomAuthenticationEntryPoint authenticationEntryPoint;

    @Autowired
    private CustomAccessDeniedHandler accessDeniedHandler;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .csrf(AbstractHttpConfigurer::disable)

                //cors
                .cors(Customizer.withDefaults())

                //Politica de sessão
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                //Handlers de autenticação e autorização
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                )

                //Autorização
                .authorizeHttpRequests(auth ->
                        auth
                                .requestMatchers("/swagger-ui/index", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                                .requestMatchers(HttpMethod.POST, "/usuarios/auth/*").permitAll()
                                .requestMatchers(HttpMethod.GET, "/usuarios", "/motoboy").hasAnyAuthority("ADMIN", "MOTOBOY", "SOLICITANTE_FRETE")
                                .requestMatchers("/motoboys/*").hasAuthority("MOTOBOY")
                                .requestMatchers(HttpMethod.GET, "/fretes/*").hasAnyAuthority("MOTOBOY", "SOLICITANTE_FRETE")
                                .requestMatchers(HttpMethod.PUT, "/fretes/*").hasAuthority("MOTOBOY")
                                .requestMatchers(HttpMethod.POST, "/fretes/*").hasAuthority("SOLICITANTE_FRETE")
                                .requestMatchers(HttpMethod.DELETE, "/motoboys/*").hasAuthority("MOTOBOY")
                                .requestMatchers(HttpMethod.DELETE, "/fretes/*").hasAuthority("SOLICITANTE_FRETE")
                    .anyRequest().permitAll())

                .addFilterBefore(securityFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public AuthenticationManager authorizationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
