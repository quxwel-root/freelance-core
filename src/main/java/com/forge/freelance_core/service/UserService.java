package com.forge.freelance_core.service;

import com.forge.freelance_core.dto.UserLoginDto;
import com.forge.freelance_core.dto.UserProfileDto;
import com.forge.freelance_core.dto.UserRegistrationDto;
import com.forge.freelance_core.model.User;
import com.forge.freelance_core.repository.ReviewRepository;
import com.forge.freelance_core.repository.UserRepository;
import com.forge.freelance_core.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final ReviewRepository reviewRepository;
    private final FinanceService financeService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil, ReviewRepository reviewRepository, FinanceService financeService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.reviewRepository = reviewRepository;
        this.financeService = financeService;
    }
    @Transactional
    public User registerUser(UserRegistrationDto dto) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Користувач з таким email вже існує");
        }
        User user = new User();
        user.setEmail(dto.email());
        user.setUsername(dto.username());
        user.setRole(dto.role());

        String hashedPassword = passwordEncoder.encode(dto.password());
        user.setPassword(hashedPassword);

       User savedUser = userRepository.save(user);
       financeService.createWalletForUser(savedUser);
       return savedUser;
    }
    public String loginUser(UserLoginDto dto) {
        User user = userRepository.findByEmail(dto.email())
                .orElseThrow(() -> new IllegalArgumentException("Неправильний email або пароль"));

        if (!passwordEncoder.matches(dto.password(), user.getPassword())) {
            throw new IllegalArgumentException("Неправильний email або пароль");
        }

        return jwtUtil.generateToken(user.getEmail(), user.getRole().name());
    }
    public UserProfileDto getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Користувача не знайдено"));

        double avgRating = reviewRepository.getAverageRatingByUserId(user.getId());
        long reviewCount = reviewRepository.countByReviewedId(user.getId());

        return UserProfileDto.builder()
                .email(user.getEmail())
                .username(user.getUsername())
                .role(user.getRole().name())
                .accountType(user.getAccountType())
                .averageRating(avgRating)
                .reviewCount(reviewCount)
                .build();
    }
}
