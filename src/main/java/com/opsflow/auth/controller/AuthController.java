package com.opsflow.auth.controller;


import com.opsflow.auth.dto.LoginRequest;
import com.opsflow.auth.dto.LoginResponse;
import com.opsflow.auth.dto.RegisterRequest;
import com.opsflow.auth.dto.RegisterResponse;
import com.opsflow.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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

}
