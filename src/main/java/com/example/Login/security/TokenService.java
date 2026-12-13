package com.example.Login.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TokenService {

    private static final String EMISSOR = "auth-api";
    private static final Duration VALIDADE = Duration.ofHours(2);

    private final Algorithm algoritmo;

    // A chave vem de fora (variável JWT_SECRET), nunca do código.
    public TokenService(@Value("${api.security.token.secret}") String segredo) {
        this.algoritmo = Algorithm.HMAC256(segredo);
    }

    public String gerar(String login) {
        try {
            return JWT.create()
                    .withIssuer(EMISSOR)
                    .withSubject(login)
                    .withExpiresAt(Instant.now().plus(VALIDADE))
                    .sign(algoritmo);
        } catch (JWTCreationException e) {
            throw new RuntimeException("Erro ao gerar o token de acesso.", e);
        }
    }

    // Devolve o login dono do token, ou null se o token for inválido ou estiver vencido.
    public String validar(String token) {
        try {
            return JWT.require(algoritmo).withIssuer(EMISSOR).build().verify(token).getSubject();
        } catch (JWTVerificationException e) {
            return null;
        }
    }
}
