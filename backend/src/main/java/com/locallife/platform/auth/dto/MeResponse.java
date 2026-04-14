package com.locallife.platform.auth.dto;

import com.locallife.platform.user.UserRole;

public record MeResponse(Long id, String email, UserRole role) {
}
