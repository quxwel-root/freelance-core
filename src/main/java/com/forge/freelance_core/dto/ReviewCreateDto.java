package com.forge.freelance_core.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReviewCreateDto(
        @NotNull(message = "ID проєкту обовязкове")
        Long projectId,
        @Min(value = 1, message = "Мінімальна оцінка - 1")
        @Max(value = 5, message = "Максимальна оцінка - 5")
        int rating,

        @NotBlank(message = "Коментар не може бути порожнім")
        String comment
) {
}
