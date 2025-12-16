package com.fooddelivery.auth.service;

import com.fooddelivery.auth.dto.LoginResponse;
import com.fooddelivery.auth.dto.RefreshTokenRequest;
import com.fooddelivery.user.entity.User;

public interface RefreshTokenService {

    public String createRefreshToken(User user);

    public LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest);

    public void logoutUser (Long id);
}