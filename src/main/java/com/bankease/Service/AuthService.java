package com.bankease.Service;

import com.bankease.RequestDTO.AuthLoginRequest;
import com.bankease.RequestDTO.RefreshTokenRequest;
import com.bankease.ResponseDTO.AuthResponse;

public interface AuthService {
    AuthResponse login(AuthLoginRequest request);
    AuthResponse refresh(RefreshTokenRequest request);
}

