package com.mealmind.backend.dto.auth;

import java.time.LocalDateTime;

public record RegisterResponse(Long id, String username, String name, LocalDateTime createdAt) {
}
