package com.forge.freelance_core.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserLoginDto(
        @NotBlank(message = "Email не може бути порожнім")
        @Email(message = "Неправильний формат Email")
        String email,

        @NotBlank(message = "Пароль не може бути порожнім")
        String password
) {
}
