package com.forge.freelance_core.dto;

import com.forge.freelance_core.model.AccountType;
import com.forge.freelance_core.model.UserRole;
import lombok.Builder;
import lombok.Data;


@Builder
public record UserProfileDto(
    String email,
    String username,
    String role,
    AccountType accountType,
    double averageRating,
    long reviewCount

) {

}
