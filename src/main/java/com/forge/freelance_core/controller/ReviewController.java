package com.forge.freelance_core.controller;

import com.forge.freelance_core.dto.ReviewCreateDto;
import com.forge.freelance_core.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }
    @PostMapping("/leave")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<String> leaveReview(
            @Valid @RequestBody ReviewCreateDto dto,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.User principal
            ) {
        reviewService.leaveReview(dto, principal.getUsername());

        return ResponseEntity.ok("Відгук успішно збережено! Рейтинг фрілансера оновлено.");
    }
}
