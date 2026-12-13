package com.example.Login.controller;

import com.example.Login.dto.UserResponse;
import com.example.Login.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String login, @RequestParam String senha) {
        try {
            return ResponseEntity.ok(authService.autenticar(login, senha));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @PostMapping("/register")
    public ResponseEntity<String> registrar(@RequestParam String login, @RequestParam String senha) {
        try {
            return ResponseEntity.ok(authService.createUser(login, senha));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // Exige token. Devolve só id e login: a senha não aparece.
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> listar() {
        return ResponseEntity.ok(authService.listarTodos().stream().map(UserResponse::de).toList());
    }

    // "Principal" é quem o TokenFilter autenticou: cada um só mexe na própria conta.
    @PutMapping("/update")
    public ResponseEntity<String> atualizar(Principal usuario, @RequestParam String novaSenha) {
        try {
            return ResponseEntity.ok(authService.atualizarSenha(usuario.getName(), novaSenha));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/deletar")
    public ResponseEntity<String> deletar(Principal usuario) {
        try {
            return ResponseEntity.ok(authService.deletarUser(usuario.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
