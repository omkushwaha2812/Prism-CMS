package com.prism.prism_backend.service;

import com.prism.prism_backend.dto.*;
import com.prism.prism_backend.entity.*;
import com.prism.prism_backend.repository.*;
import com.prism.prism_backend.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    @Value("${jwt.refresh-expiration}") private long refreshExpiration;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.getUsername()))
            throw new RuntimeException("Username already exists");
        var user = User.builder().username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword())).role("USER").build();
        userRepository.save(user);
        var details = userDetailsService.loadUserByUsername(user.getUsername());
        return AuthResponse.builder().accessToken(jwtUtil.generateToken(details))
                .refreshToken(createRefreshToken(user))
                .username(user.getUsername()).role(user.getRole()).build();
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));
        var user = userRepository.findByUsername(req.getUsername()).orElseThrow();
        refreshTokenRepository.deleteAllByUser(user);
        var details = userDetailsService.loadUserByUsername(user.getUsername());
        return AuthResponse.builder().accessToken(jwtUtil.generateToken(details))
                .refreshToken(createRefreshToken(user))
                .username(user.getUsername()).role(user.getRole()).build();
    }

    @Transactional
    public AuthResponse refresh(RefreshRequest req) {
        var stored = refreshTokenRepository.findByToken(req.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Invalid token"));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(LocalDateTime.now()))
            throw new RuntimeException("Token expired");
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);
        var details = userDetailsService.loadUserByUsername(stored.getUser().getUsername());
        return AuthResponse.builder().accessToken(jwtUtil.generateToken(details))
                .refreshToken(createRefreshToken(stored.getUser()))
                .username(stored.getUser().getUsername()).role(stored.getUser().getRole()).build();
    }

    @Transactional
    public void logout(String username) {
        var user = userRepository.findByUsername(username).orElseThrow();
        refreshTokenRepository.deleteAllByUser(user);
    }

    private String createRefreshToken(User user) {
        var rt = RefreshToken.builder().token(UUID.randomUUID().toString()).user(user)
                .expiresAt(LocalDateTime.now().plusSeconds(refreshExpiration/1000)).revoked(false).build();
        refreshTokenRepository.save(rt);
        return rt.getToken();
    }
}