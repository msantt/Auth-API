package com.example.Login;

import com.example.Login.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowTests {

    @Autowired MockMvc mvc;
    @Autowired UserRepository repo;

    @BeforeEach
    void limpa() {
        repo.deleteAll();
    }

    private String cadastraELoga(String login, String senha) throws Exception {
        mvc.perform(post("/auth/register").param("login", login).param("senha", senha)).andExpect(status().isOk());
        return mvc.perform(post("/auth/login").param("login", login).param("senha", senha))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    @Test
    void senhaFicaSalvaComoHash() throws Exception {
        cadastraELoga("ana", "Segredo123");
        String salvo = repo.findByLogin("ana").orElseThrow().getSenha();
        assertThat(salvo).isNotEqualTo("Segredo123").startsWith("$2");
    }

    @Test
    void senhaErradaNaoGeraToken() throws Exception {
        cadastraELoga("ana", "Segredo123");
        mvc.perform(post("/auth/login").param("login", "ana").param("senha", "errada"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listarSemTokenEhBloqueado() throws Exception {
        mvc.perform(get("/users")).andExpect(status().isUnauthorized());
        mvc.perform(get("/users").header("Authorization", "Bearer token-falso")).andExpect(status().isUnauthorized());
    }

    @Test
    void listarComTokenNaoMostraSenha() throws Exception {
        String token = cadastraELoga("ana", "Segredo123");
        mvc.perform(get("/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].login").value("ana"))
                .andExpect(content().string(not(containsString("senha"))));
    }

    @Test
    void cadaUmSoTrocaAPropriaSenha() throws Exception {
        cadastraELoga("ana", "Segredo123");
        String tokenBeto = cadastraELoga("beto", "Outra456");
        mvc.perform(put("/users/me/password").param("novaSenha", "Nova789").header("Authorization", "Bearer " + tokenBeto))
                .andExpect(status().isOk());
        // A senha da Ana continua a mesma; a do Beto mudou.
        mvc.perform(post("/auth/login").param("login", "ana").param("senha", "Segredo123")).andExpect(status().isOk());
        mvc.perform(post("/auth/login").param("login", "beto").param("senha", "Nova789")).andExpect(status().isOk());
    }

    @Test
    void deletarSemTokenEhBloqueado() throws Exception {
        cadastraELoga("ana", "Segredo123");
        mvc.perform(delete("/users/me")).andExpect(status().isUnauthorized());
        assertThat(repo.findByLogin("ana")).isPresent();
    }

    @Test
    void apagarAPropriaContaComToken() throws Exception {
        cadastraELoga("ana", "Segredo123");
        String tokenBeto = cadastraELoga("beto", "Outra456");
        mvc.perform(delete("/users/me").header("Authorization", "Bearer " + tokenBeto)).andExpect(status().isOk());
        // Só a conta do Beto saiu.
        assertThat(repo.findByLogin("beto")).isEmpty();
        assertThat(repo.findByLogin("ana")).isPresent();
    }

    @Test
    void documentacaoSwaggerEhPublica() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Auth-API"));
    }
}
