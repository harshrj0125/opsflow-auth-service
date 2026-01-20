package com.opsflow.auth.service;

import com.opsflow.auth.domain.RefreshToken;
import com.opsflow.auth.domain.Role;
import com.opsflow.auth.domain.UserAuth;
import com.opsflow.auth.dto.LoginResponse;
import com.opsflow.auth.exception.EmailAlreadyExistsException;
import com.opsflow.auth.exception.InvalidCredentialsException;
import com.opsflow.auth.exception.InvalidTokenException;
import com.opsflow.auth.repository.RefreshTokenRepository;
import com.opsflow.auth.repository.UserAuthRepository;
import com.opsflow.auth.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserAuthRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenRepository refreshTokenRepo;
    private final JwtUtil jwtUtil;


    public AuthServiceImpl(UserAuthRepository userRepo, PasswordEncoder passwordEncoder, RefreshTokenRepository refreshTokenRepo, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenRepo = refreshTokenRepo;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public UUID register(String email, String password, Role role) {

        if (userRepo.existsByEmail(email)) {
            throw new EmailAlreadyExistsException("Email already registered");
        }

        UserAuth user = UserAuth.builder()
                .id(UUID.randomUUID())
                .email(email)
                .passwordHash(passwordEncoder.encode(password))
                .role(role)
                .isActive(true)
                .build();

        userRepo.save(user);

        return user.getId();
    }

    @Override
    public LoginResponse login(String email, String password) {
        var user = userRepo.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getRole());

        String refreshTokenValue = UUID.randomUUID().toString();

        RefreshToken refreshToken = RefreshToken.builder()
                .id(UUID.randomUUID())
                .userId(user.getId())
                .token(refreshTokenValue)
                .expiry(LocalDateTime.now().plusDays(7))
                .revoked(false)
                .build();

        refreshTokenRepo.save(refreshToken);

        return new LoginResponse(accessToken, refreshTokenValue);
    }

    @Override
    public String refreshAccessToken(String refreshTokenValue) {

        var token = refreshTokenRepo.findByToken(refreshTokenValue)
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        if (token.getRevoked()) {
            throw new InvalidTokenException("Token revoked");
        }

        if (token.getExpiry().isBefore(LocalDateTime.now())) {
            throw new InvalidTokenException("Refresh token expired");
        }

        var user = userRepo.findById(token.getUserId())
                .orElseThrow(() -> new InvalidTokenException("User not found"));

        return jwtUtil.generateAccessToken(user.getId(), user.getRole());
    }

    @Override
    public void logout(String refreshTokenValue) {

        var token = refreshTokenRepo.findByToken(refreshTokenValue)
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        token.setRevoked(true);
        refreshTokenRepo.save(token);
    }

    @Override
    public UUID validateTokenAndGetUser(String token) {
        return jwtUtil.validateAndExtractUserId(token);
    }


}


