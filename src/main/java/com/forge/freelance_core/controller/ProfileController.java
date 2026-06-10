package com.forge.freelance_core.controller;

import com.forge.freelance_core.dto.UserProfileDto;
import com.forge.freelance_core.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<UserProfileDto> getMyProfile(Authentication auth) {
        return ResponseEntity.ok(userService.getUserProfile(auth.getName()));
    }
}