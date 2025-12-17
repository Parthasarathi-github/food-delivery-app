package com.fooddelivery.auth.service;

import com.fooddelivery.auth.dto.LoginResponse;
import com.fooddelivery.auth.dto.RefreshTokenRequest;
import com.fooddelivery.user.entity.User;

public interface RefreshTokenService {

     String createRefreshToken(User user, String deviceId, String deviceName);

     LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest);

     void logoutUser (Long id);

     void logoutDevice(User user, String token);

     void logoutAll (User user);
}