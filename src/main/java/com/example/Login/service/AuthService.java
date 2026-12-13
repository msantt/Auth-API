package com.example.Login.service;

import com.example.Login.model.User;
import com.example.Login.repository.UserRepository;
import com.example.Login.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    // Cadastro: salva o hash da senha, nunca a senha em si.
    public String createUser(String login, String senha) {
        if (userRepository.findByLogin(login).isPresent()) {
            throw new RuntimeException("Erro: Usuário já cadastrado!");
        }
        User novoUser = new User();
        novoUser.setLogin(login);
        novoUser.setSenha(passwordEncoder.encode(senha));
        userRepository.save(novoUser);
        return "Usuário cadastrado com sucesso!";
    }

    // Login: compara a senha digitada com o hash e devolve um token JWT.
    // A mesma mensagem para "não existe" e "senha errada" não revela quais logins existem.
    public String autenticar(String login, String senha) {
        User user = userRepository.findByLogin(login)
                .filter(u -> passwordEncoder.matches(senha, u.getSenha()))
                .orElseThrow(() -> new RuntimeException("Login ou senha inválidos."));
        return tokenService.gerar(user.getLogin());
    }

    public List<User> listarTodos() {
        return userRepository.findAll();
    }

    // Troca a senha de quem está logado (o login vem do token, não da requisição).
    public String atualizarSenha(String login, String novaSenha) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado para atualizar!"));
        user.setSenha(passwordEncoder.encode(novaSenha));
        userRepository.save(user);
        return "Senha atualizada com sucesso";
    }

    // Apaga a conta de quem está logado.
    public String deletarUser(String login) {
        User user = userRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado para deletar!"));
        userRepository.delete(user);
        return "Usuário deletado com sucesso!";
    }
}
