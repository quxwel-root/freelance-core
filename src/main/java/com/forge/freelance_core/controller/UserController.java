package com.forge.freelance_core.controller;

import com.forge.freelance_core.dto.UserLoginDto;
import com.forge.freelance_core.dto.UserRegistrationDto;
import com.forge.freelance_core.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(
            @Valid @RequestBody UserRegistrationDto dto) {
            userService.registerUser(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body("Користувач успішно зареєстрований");
    }
    @PostMapping("/login")
    public ResponseEntity<String> loginUser(@Valid @RequestBody UserLoginDto dto) {
        String responseMessage = userService.loginUser(dto);
        return ResponseEntity.ok(responseMessage);
    }
}
