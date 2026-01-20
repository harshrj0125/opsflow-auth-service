package com.opsflow.auth.controller;


import com.opsflow.auth.dto.LoginRequest;
import com.opsflow.auth.dto.LoginResponse;
import com.opsflow.auth.dto.RegisterRequest;
import com.opsflow.auth.dto.RegisterResponse;
import com.opsflow.auth.dto.RefreshRequest;
import com.opsflow.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterResponse register(@RequestBody @Valid RegisterRequest request) {

        var userId = authService.register(
                request.getEmail(),
                request.getPassword(),
                request.getRole()
        );

        return new RegisterResponse(userId);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest request) {
        return authService.login(request.getEmail(), request.getPassword());
    }

    @PostMapping("/refresh")
    public Map<String, String> refresh(@RequestBody @Valid RefreshRequest request) {

        String newAccessToken = authService.refreshAccessToken(request.getRefreshToken());

        return Map.of("accessToken", newAccessToken);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestBody @Valid RefreshRequest request) {
        authService.logout(request.getRefreshToken());
    }

    @GetMapping("/validate")
    public Map<String, String> validate(@RequestHeader("Authorization") String header) {

        String token = header.replace("Bearer ", "");

        var userId = authService.validateTokenAndGetUser(token);

        return Map.of("userId", userId.toString());
    }


}
