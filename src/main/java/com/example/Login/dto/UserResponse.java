package com.example.Login.dto;

import com.example.Login.model.User;

// O que a API devolve sobre um usuário. A senha (mesmo o hash) nunca sai daqui.
public record UserResponse(Long id, String login) {

    public static UserResponse de(User user) {
        return new UserResponse(user.getId(), user.getLogin());
    }
}
