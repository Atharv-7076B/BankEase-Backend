package com.bankease.Service;

import com.bankease.Model.RefreshToken;
import com.bankease.Model.User;

public interface RefreshTokenService {
    RefreshToken createOrReplace(User user);
    RefreshToken verify(String token);
}

