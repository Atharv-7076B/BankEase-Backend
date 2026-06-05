package com.bankease.Service.Impl;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import static com.bankease.Domain.UserStatus.INACTIVE;
import com.bankease.Model.RefreshToken;
import com.bankease.Model.User;
import com.bankease.Repository.UserRepository;
import com.bankease.RequestDTO.AuthLoginRequest;
import com.bankease.RequestDTO.RefreshTokenRequest;
import com.bankease.ResponseDTO.AuthResponse;
import com.bankease.Security.JwtService;
import com.bankease.Service.AuthService;
import com.bankease.Service.RefreshTokenService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long LOCK_WINDOW_SECONDS = 300;

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    private final Map<String, AttemptState> loginAttempts = new ConcurrentHashMap<>();

    @Override
    public AuthResponse login(AuthLoginRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        enforceLock(email);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword())
            );
        } catch (BadCredentialsException ex) {
            registerFailure(email);
            throw new IllegalArgumentException("Invalid email or password");
        }

        clearFailures(email);

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getStatus() == INACTIVE) {
            throw new IllegalArgumentException("User is inactive. Contact an administrator.");
        }

        String accessToken = jwtService.generateAccessToken(user);
        RefreshToken refreshToken = refreshTokenService.createOrReplace(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationMs() / 1000)
            .role(user.getRole().name())
            .accountNumber(user.getAccountNumber())
                .build();
    }

    @Override
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.verify(request.getRefreshToken());
        User user = refreshToken.getUser();

        String accessToken = jwtService.generateAccessToken(user);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(jwtService.getAccessTokenExpirationMs() / 1000)
            .role(user.getRole().name())
            .accountNumber(user.getAccountNumber())
                .build();
    }

    private void enforceLock(String email) {
        AttemptState state = loginAttempts.get(email);
        if (state == null) {
            return;
        }

        long elapsed = Instant.now().getEpochSecond() - state.lastFailureEpoch;
        if (state.failures >= MAX_FAILED_ATTEMPTS && elapsed < LOCK_WINDOW_SECONDS) {
            throw new IllegalArgumentException("Too many failed attempts. Try again later.");
        }

        if (elapsed >= LOCK_WINDOW_SECONDS) {
            loginAttempts.remove(email);
        }
    }

    private void registerFailure(String email) {
        loginAttempts.compute(email, (key, current) -> {
            long now = Instant.now().getEpochSecond();
            if (current == null || now - current.lastFailureEpoch >= LOCK_WINDOW_SECONDS) {
                return new AttemptState(1, now);
            }
            current.failures++;
            current.lastFailureEpoch = now;
            return current;
        });
    }

    private void clearFailures(String email) {
        loginAttempts.remove(email);
    }

    private static class AttemptState {
        private int failures;
        private long lastFailureEpoch;

        private AttemptState(int failures, long lastFailureEpoch) {
            this.failures = failures;
            this.lastFailureEpoch = lastFailureEpoch;
        }
    }
}

