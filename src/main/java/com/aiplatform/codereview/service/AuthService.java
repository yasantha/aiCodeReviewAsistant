package com.aiplatform.codereview.service;

import com.aiplatform.codereview.api.dto.AuthResponse;
import com.aiplatform.codereview.api.dto.LoginRequest;
import com.aiplatform.codereview.api.dto.RegisterRequest;
import com.aiplatform.codereview.domain.Role;
import com.aiplatform.codereview.domain.UserAccount;
import com.aiplatform.codereview.repository.UserAccountRepository;
import com.aiplatform.codereview.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserAccountRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already in use");
        }
        Role role = parseRole(request.role());
        UserAccount account = new UserAccount();
        account.setEmail(request.email().toLowerCase(Locale.ROOT));
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        account.setRole(role);
        userRepository.save(account);

        String token = jwtService.generate(account.getEmail(), account.getRole().name());
        return new AuthResponse(token);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        var user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        String token = jwtService.generate(user.getEmail(), user.getRole().name());
        return new AuthResponse(token);
    }

    private Role parseRole(String rawRole) {
        try {
            return Role.valueOf(rawRole.toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new IllegalArgumentException("Role must be USER or ADMIN");
        }
    }
}
