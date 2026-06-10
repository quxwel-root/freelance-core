package com.forge.freelance_core.dto;

import com.forge.freelance_core.model.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserRegistrationDto(
        @NotBlank(message = "Email не може бути порожнім")
        @Email(message = "Неправильний формат email-адреси")
        String email,

        @NotBlank(message = "Пароль не може бути порожнім")
        @Size(min = 6, max = 50, message = "Пароль має містити від 6 до 50 символів")
        String password,

        @NotBlank(message = "Ім'я користувача не може бути порожнім")
        @Size(min = 3, max = 50, message = "Ім'я має містити від 3 до 50 символів")
        String username,

        @NotNull(message = "Роль обов'язкова")
        @Schema(type = "string", example = "USER")
        UserRole role
) {
}