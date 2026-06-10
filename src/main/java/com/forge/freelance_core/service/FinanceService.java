package com.forge.freelance_core.service;

import com.forge.freelance_core.dto.WalletResponseDto;
import com.forge.freelance_core.model.*;
import com.forge.freelance_core.repository.TransactionRepository;
import com.forge.freelance_core.repository.UserRepository;
import com.forge.freelance_core.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class FinanceService {
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public FinanceService(WalletRepository walletRepository, TransactionRepository transactionRepository, UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
    }
    @Transactional
    public Wallet createWalletForUser(com.forge.freelance_core.model.User user) {
        Wallet wallet = new Wallet();
        wallet.setUser(user);
        return walletRepository.save(wallet);
    }

    @Transactional
    public void deposit(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сума поповнення має бути більшою за нуль");
        }
        Wallet wallet = walletRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() ->  new IllegalArgumentException("Гаманець не знайдено"));

        wallet.setBalance(wallet.getBalance().add(amount));
        walletRepository.save(wallet);

        recordTransaction(wallet, amount, TransactionType.DEPOSIT);
    }
    @Transactional
    public void holdFunds(Long userId, BigDecimal amount) {
        Wallet wallet = walletRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new IllegalArgumentException("Гаманець не знайдено"));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Недостатьно коштів на балансі для старту проєкту. Поповніть рахунок.");
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));
        wallet.setHoldBalance(wallet.getHoldBalance().add(amount));
        walletRepository.save(wallet);

        recordTransaction(wallet, amount, TransactionType.HOLD);
    }
    @Transactional
    public void releaseFunds(Long clientId, Long freelancerId, BigDecimal amount) {
        Wallet clientWallet = walletRepository.findByUserIdForUpdate(clientId)
                .orElseThrow(() -> new IllegalArgumentException("Гаманець клієнта не знайдено"));

        Wallet freelancerWallet = walletRepository.findByUserIdForUpdate(freelancerId)
                .orElseThrow(() -> new IllegalArgumentException("Гаманець фрілансера не знайдено"));

        if (clientWallet.getHoldBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Критична помилка: сума в холді менша за суму виплати!");
        }

        clientWallet.setHoldBalance(clientWallet.getHoldBalance().subtract(amount));
        walletRepository.save(clientWallet);
        recordTransaction(clientWallet, amount, TransactionType.RELEASE);

        freelancerWallet.setBalance(freelancerWallet.getBalance().add(amount));
        walletRepository.save(freelancerWallet);
        recordTransaction(freelancerWallet, amount, TransactionType.DEPOSIT);



    }
    private void recordTransaction(Wallet wallet, BigDecimal amount, TransactionType type) {
        Transaction transaction = new Transaction();
        transaction.setWallet(wallet);
        transaction.setAmount(amount);
        transaction.setType(type);
        transactionRepository.save(transaction);
    }
    @Transactional(readOnly = true)
    public WalletResponseDto getMyWallet(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Користувача не знайдено"));

        Wallet wallet = walletRepository.findByUserIdForUpdate(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Гаманець не знайдено"));

        return new WalletResponseDto(wallet.getBalance(), wallet.getHoldBalance());
    }
    @Transactional
    public void depositByEmail(String email, BigDecimal amount) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Користувача не знайдено"));
        deposit(user.getId(), amount);
    }

}
