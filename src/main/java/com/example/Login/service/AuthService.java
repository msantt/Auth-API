package com.example.Login.service;

import com.example.Login.model.User;
import com.example.Login.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    public String autenticar(String loginDigitado,String senhaDigitada){

        Optional<User> userOptional = userRepository.findByLogin(loginDigitado);

        if (userOptional.isEmpty()){
            throw new RuntimeException("Usuário não encontrado!");
        }

        User userBanco = userOptional.get();

        if (!userBanco.getSenha().equals(senhaDigitada)){
            throw new RuntimeException("Senha incorreta!");
        }

        return "Login efetuado com sucesso! Aqui geraremos um token em breve.";

    };
}
