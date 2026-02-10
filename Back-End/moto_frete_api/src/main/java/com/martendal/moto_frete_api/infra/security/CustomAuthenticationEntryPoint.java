package com.martendal.moto_frete_api.infra.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.martendal.moto_frete_api.exception.response.FieldErrorResponse;
import com.martendal.moto_frete_api.exception.response.ResponseException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper mapper = new ObjectMapper();
    FieldErrorResponse fieldError;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException
    ) throws IOException {

        String message;

        if (authException instanceof BadCredentialsException) {
            fieldError =  new FieldErrorResponse("senha", authException.getMessage());
            message = "Usuario ou senha invalido";
        } else if (authException.getMessage() != null &&
                authException.getMessage().toLowerCase().contains("expired")) {
            fieldError =  new FieldErrorResponse("token", authException.getMessage());
            message = "Token inválido ou expirado";
        } else {
            message = authException.getMessage();
        }

        ResponseException body = new ResponseException(
                message,
                HttpServletResponse.SC_UNAUTHORIZED,
                System.currentTimeMillis(),
                List.of(fieldError)
        );

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write(mapper.writeValueAsString(body));
    }

}

