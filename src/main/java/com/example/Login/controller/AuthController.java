package com.example.Login.controller;

import com.example.Login.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Rotas abertas: entrar no sistema (cadastro e login).
@Tag(name = "Autenticação", description = "Cadastro e login (sem token)")
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Cadastra um usuário")
    @PostMapping("/register")
    public ResponseEntity<String> registrar(@RequestParam String login, @RequestParam String senha) {
        try {
            return ResponseEntity.ok(authService.createUser(login, senha));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Confere a senha e devolve o token JWT")
    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String login, @RequestParam String senha) {
        try {
            return ResponseEntity.ok(authService.autenticar(login, senha));
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }
}
