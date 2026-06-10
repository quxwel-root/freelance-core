package com.forge.freelance_core.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DepositDto(
        @NotNull(message = "Сума не може бути порожньою")
        @DecimalMin(value = "1.00", message = "Мінімальна сума поповнення: 1.00")
        BigDecimal amount
) {
}
