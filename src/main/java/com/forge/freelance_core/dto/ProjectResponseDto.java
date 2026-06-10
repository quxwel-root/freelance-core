package com.forge.freelance_core.dto;

import com.forge.freelance_core.model.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
public class ProjectResponseDto {
    private Long id;
    private String title;
    private String description;
    private BigDecimal budget;
    private ProjectStatus status;
    private String clientUsername;
    private LocalDateTime createdAt;
}
