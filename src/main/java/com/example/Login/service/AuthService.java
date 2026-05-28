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
import java.time.ZoneId; // Alterado para evitar o bug do offset
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    private final String PALAVRA_SECRETA = "minha-chave";

    // 1. Metodo para Salvar o usuário no PostgreSQL (Cadastro)
    public String createUser(String login, String senha) {
        // Checa com o Repository se o login já existe
        Optional<User> usuarioExistente = userRepository.findByLogin(login);
        if (usuarioExistente.isPresent()) {
            throw new RuntimeException("Erro: Usuário já cadastrado!");
        }

        // Se não existir, cria o objeto do seu Model e salva
        User novoUser = new User();
        novoUser.setLogin(login);
        novoUser.setSenha(senha);

        userRepository.save(novoUser); // Repository manda pro banco!

        return "Usuário cadastrado com sucesso!";
    }

    // 2. Método de Login Real (Autentica e gera o Token JWT)
    public String autenticar(String loginDigitado, String senhaDigitada) {
        Optional<User> userOptional = userRepository.findByLogin(loginDigitado);

        if (userOptional.isEmpty()) {
            throw new RuntimeException("Usuário não encontrado!");
        }

        User userBanco = userOptional.get();

        if (!userBanco.getSenha().equals(senhaDigitada)) {
            throw new RuntimeException("Senha incorreta!");
        }

        // Se a senha bater, gera e retorna o token de acesso
        return gerarToken(userBanco);
    } // Corrigido: Removido o ";" que estava aqui

    // 3. Método Privado para Construir o Token JWT
    private String gerarToken(User user) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(PALAVRA_SECRETA);
            return JWT.create()
                    .withIssuer("auth-api")
                    .withSubject(user.getLogin())
                    .withExpiresAt(gerarDataExpiracao())
                    .sign(algorithm);
        } catch (JWTCreationException exception) {
            throw new RuntimeException("Erro ao gerar o token de acesso.", exception);
        }
    }

    // 4. Metodo para calcular a expiração sem quebrar no fuso horário do Windows
    private Instant gerarDataExpiracao() {
        // Define 2 horas de validade usando explicitamente o fuso de Brasília/São Paulo
        return LocalDateTime.now().plusHours(2).atZone(ZoneId.of("America/Sao_Paulo")).toInstant();
    }

    // READ (Listar todos os usuários do banco)
    private java.util.List<User> listarTodos(){
        return userRepository.findAll();
    };

    private String atualizarSenha(String login, String novaSenha) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado para atualizar!"));

        user.setSenha(novaSenha);

        userRepository.save(user);

        return "Senha atualizada com sucesso";

    };

    private String deletarUser(String login){
        User user = userRepository.findByLogin(login)
                .orElseThrow(()-> new RuntimeException("Usuário não encontrado para deletar!"));

        userRepository.delete(user);

        return "Usuário deletado com sucesso!";
    };
}
