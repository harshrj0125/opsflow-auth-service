package com.opsflow.auth.service;

import com.opsflow.auth.domain.Role;
import com.opsflow.auth.dto.LoginResponse;

import java.util.UUID;

public interface AuthService {

    UUID register(String email, String password, Role role);
    LoginResponse login(String email, String password);
}
