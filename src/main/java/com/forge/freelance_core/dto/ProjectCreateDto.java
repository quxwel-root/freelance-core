package com.forge.freelance_core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProjectCreateDto {
    @NotBlank(message = "Назва проєкту не може бути порожньою")
    @Size(min = 5, max = 100, message = "Назва проєкту має бути від 5 до 100 символів")
    private String title;

    @NotBlank(message = "Опис проєкту не може бути порожнім")
    @Size(min = 20, message = "Опис проєкту має бути не менше 20 символів")
    private String description;

    @NotNull(message = "Бюджет є обовязковим полем")
    @Positive(message = "Бюджет проєкту має бути більшим за нуль")
    private BigDecimal budget;

    @NotNull(message = "ID клієнта є обовязковим")
    private Long clientId;
}
