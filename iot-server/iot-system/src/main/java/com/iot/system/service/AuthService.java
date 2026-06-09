package com.iot.system.service;

import com.iot.common.dto.LoginRequest;
import com.iot.common.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}
