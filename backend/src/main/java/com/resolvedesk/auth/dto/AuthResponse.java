package com.resolvedesk.auth.dto;

import com.resolvedesk.user.dto.UserResponse;

public record AuthResponse(String token, long expiresInMinutes, UserResponse user) {
}
