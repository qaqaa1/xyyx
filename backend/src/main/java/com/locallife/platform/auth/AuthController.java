package com.locallife.platform.auth;

import com.locallife.platform.auth.dto.AuthResponse;
import com.locallife.platform.auth.dto.LoginRequest;
import com.locallife.platform.auth.dto.MeResponse;
import com.locallife.platform.auth.dto.RegisterRequest;
import com.locallife.platform.security.PlatformUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal PlatformUserDetails principal) {
        return authService.me(principal);
    }
}
