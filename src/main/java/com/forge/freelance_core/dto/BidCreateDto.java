package com.forge.freelance_core.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BidCreateDto {
    private Long projectId;
    private BigDecimal amount;
    private String coverLetter;
}
