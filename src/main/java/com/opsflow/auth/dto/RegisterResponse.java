package com.opsflow.auth.dto;

import java.util.UUID;

public class RegisterResponse {

    private UUID userId;

    public RegisterResponse(UUID userId) {
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}
