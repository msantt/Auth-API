package com.example.Login.controller;

import com.example.Login.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// REMOVIDO: import javax.swing.*; (Evita sujeira e conflitos no código)

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestParam String login, @RequestParam String senha) {
        try {
            String token = authService.autenticar(login, senha);
            return ResponseEntity.ok(token);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    } // Corrigido: Removido o ";" que estava aqui

    @PostMapping("/register")
    public ResponseEntity<String> registrar(@RequestParam String login, @RequestParam String senha) {
        try {
            String resposta = authService.createUser(login, senha);
            return ResponseEntity.ok(resposta);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}