package com.martendal.moto_frete_api.infra.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.martendal.moto_frete_api.dto.DadosTokenDTO;
import com.martendal.moto_frete_api.entity.usuario.RoleUsuario;
import com.martendal.moto_frete_api.entity.usuario.Usuario;
import com.martendal.moto_frete_api.repository.MotoboyRepository;
import com.martendal.moto_frete_api.repository.SolicitanteFreteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {

    @Value("${api.security.token.secret}")
    private String secret;

    public String gerarToken(DadosTokenDTO dados) {
        try{
            Algorithm algorithm = Algorithm.HMAC256(secret);
            var builder = JWT.create()
                    .withIssuer("auth-api")
                    .withSubject(dados.login())
                    .withExpiresAt(generatExpirationDate())
                    .withClaim("userId", dados.userId())
                    .withClaim("role", dados.role().name());

            if (dados.motoboy() != null) {
                builder.withClaim("motoboyId", dados.motoboy().id());
            }

            if (dados.solicitanteFrete() != null) {
                builder.withClaim("solicitanteId", dados.solicitanteFrete().id());
            }

            return builder.sign(algorithm);
        }catch(JWTCreationException e){
            throw new RuntimeException("Erro ao gerar token JWT");
        }
    }

    public String validateToken(String token){
        try{
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm)
                .withIssuer("auth-api")
                .build()
                .verify(token)
                .getSubject();
        }catch(TokenExpiredException e){
            throw new BadCredentialsException("Token expirado");

        }catch (Exception e){
            throw new BadCredentialsException("Token inválido");
        }
    }


    private Instant generatExpirationDate(){
        return LocalDateTime.now().plusHours(4).toInstant(ZoneOffset.of("-03:00"));
    }
}
