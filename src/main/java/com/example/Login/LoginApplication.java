package com.example.Login;

import jakarta.annotation.PostConstruct; // Import importante!
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone; // Import importante!

@SpringBootApplication
public class LoginApplication {

    @PostConstruct
    public void init() {
        // Força a aplicação inteira a usar o fuso horário correto
        TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
    }

    public static void main(String[] args) {
        SpringApplication.run(LoginApplication.class, args);
    }
}