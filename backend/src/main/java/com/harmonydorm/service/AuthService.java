package com.harmonydorm.service;

import com.harmonydorm.dto.LoginRequest;
import com.harmonydorm.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
    void logout(String token);
}
