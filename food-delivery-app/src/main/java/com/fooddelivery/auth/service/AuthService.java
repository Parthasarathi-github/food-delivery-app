package com.fooddelivery.auth.service;

import com.fooddelivery.auth.dto.LoginRequest;
import com.fooddelivery.auth.dto.LoginResponse;
import org.springframework.stereotype.Service;


@Service
public interface AuthService {
    LoginResponse login (LoginRequest loginRequest);
}
