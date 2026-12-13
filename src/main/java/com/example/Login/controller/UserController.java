package com.example.Login.controller;

import com.example.Login.dto.UserResponse;
import com.example.Login.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

// Recurso "usuários". Tudo aqui exige token.
// "me" = o usuário dono do token (o Principal que o TokenFilter autenticou).
@Tag(name = "Usuários", description = "Exigem token (botão Authorize)")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/users")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Lista os usuários (sem senha)")
    @GetMapping
    public ResponseEntity<List<UserResponse>> listar() {
        return ResponseEntity.ok(authService.listarTodos().stream().map(UserResponse::de).toList());
    }

    @Operation(summary = "Troca a minha senha")
    @PutMapping("/me/password")
    public ResponseEntity<String> trocarSenha(Principal usuario, @RequestParam String novaSenha) {
        try {
            return ResponseEntity.ok(authService.atualizarSenha(usuario.getName(), novaSenha));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @Operation(summary = "Apaga a minha conta")
    @DeleteMapping("/me")
    public ResponseEntity<String> apagarConta(Principal usuario) {
        try {
            return ResponseEntity.ok(authService.deletarUser(usuario.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
