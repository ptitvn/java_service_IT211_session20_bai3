package com.example.bai3.service;

import com.example.bai3.dto.LoginRequest;
import com.example.bai3.dto.TokenResponse;
import com.example.bai3.entity.AppUser;
import com.example.bai3.entity.UserToken;
import com.example.bai3.repository.AppUserRepository;
import com.example.bai3.repository.UserTokenRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class AuthService {
    private final AppUserRepository userRepo;
    private final UserTokenRepository tokenRepo;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(AppUserRepository userRepo, UserTokenRepository tokenRepo, JwtService jwtService) {
        this.userRepo = userRepo;
        this.tokenRepo = tokenRepo;
        this.jwtService = jwtService;
    }

    public TokenResponse login(LoginRequest request) {
        AppUser user = userRepo.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        String accessToken = jwtService.generateAccessToken(user.getUsername());
        String refreshToken = jwtService.generateRefreshToken(user.getUsername());

        UserToken token = new UserToken();
        token.setRefreshToken(refreshToken);
        token.setRevoked(false);
        token.setExpired(false);
        token.setUser(user);
        tokenRepo.save(token);

        return new TokenResponse(accessToken, refreshToken);
    }

    public TokenResponse refresh(String refreshToken) {
        Optional<UserToken> tokenOpt = tokenRepo.findByRefreshToken(refreshToken);
        if (tokenOpt.isEmpty() || tokenOpt.get().isRevoked() || tokenOpt.get().isExpired()) {
            throw new RuntimeException("Invalid refresh token");
        }

        String username = jwtService.extractUsername(refreshToken);
        String newAccessToken = jwtService.generateAccessToken(username);
        return new TokenResponse(newAccessToken, refreshToken);
    }

    public void logout(String refreshToken) {
        tokenRepo.findByRefreshToken(refreshToken)
                .ifPresent(token -> {
                    token.setRevoked(true);
                    tokenRepo.save(token);
                });
    }
}
