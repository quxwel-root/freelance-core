package com.forge.freelance_core.dto;

import java.math.BigDecimal;

public record WalletResponseDto(
        BigDecimal balance,
        BigDecimal holdBalance
) {
}
