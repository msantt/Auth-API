package com.example.Login.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.example.Login.model.User;
import com.example.Login.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;


    private final String PALAVRA_SECRETA = "minha-chave";


    public String autenticar(String loginDigitado,String senhaDigitada){

        Optional<User> userOptional = userRepository.findByLogin(loginDigitado);

        if (userOptional.isEmpty()){
            throw new RuntimeException("Usuário não encontrado!");
        }

        User userBanco = userOptional.get();

        if (!userBanco.getSenha().equals(senhaDigitada)){
            throw new RuntimeException("Senha incorreta!");
        }

        return gerarToken(userBanco);
    };

    private String gerarToken(User user){
        try {
            Algorithm algorithm = Algorithm.HMAC256(PALAVRA_SECRETA);
            return JWT.create()
                    .withIssuer("auth-api")
                    .withSubject(user.getLogin())
                    .withExpiresAt(gerarDataExpiracao())
                    .sign(algorithm);
        } catch (JWTCreationException exception){
            throw new RuntimeException("Erro ao gerar o token de acesso.", exception);
        }
    }

    private Instant gerarDataExpiracao(){
        return LocalDateTime.now().plusHours(2).toInstant(ZoneOffset.of("-30:00"));
    }
}
