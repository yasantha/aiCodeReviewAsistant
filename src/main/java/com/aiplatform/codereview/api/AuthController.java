package com.aiplatform.codereview.api;

import com.aiplatform.codereview.api.dto.AuthResponse;
import com.aiplatform.codereview.api.dto.LoginRequest;
import com.aiplatform.codereview.api.dto.RegisterRequest;
import com.aiplatform.codereview.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
