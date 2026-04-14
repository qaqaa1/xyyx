package com.locallife.platform.auth.dto;

import com.locallife.platform.user.UserRole;

public record AuthResponse(String token, String email, UserRole role) {
}
