package com.forge.freelance_core.controller;

import com.forge.freelance_core.dto.DepositDto;
import com.forge.freelance_core.dto.WalletResponseDto;
import com.forge.freelance_core.service.FinanceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {
    private final FinanceService financeService;

    public FinanceController(FinanceService financeService) {
        this.financeService = financeService;
    }
    @GetMapping("/wallet")
    public ResponseEntity<WalletResponseDto> getMyWallet(Authentication auth) {
        WalletResponseDto wallet = financeService.getMyWallet(auth.getName());
        return ResponseEntity.ok(wallet);
    }
    @PostMapping("/deposit")
    public ResponseEntity<String> depositFunds(
            @Valid @RequestBody DepositDto dto, Authentication auth
            ) {
        financeService.depositByEmail(auth.getName(), dto.amount());
        return ResponseEntity.ok("Рахунок успішно поповнено на " +dto.amount());
    }

}
