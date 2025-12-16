package com.fooddelivery.common.security;

import com.fooddelivery.auth.repository.RefreshTokenRepository;
import com.fooddelivery.auth.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class CustomLogoutHandler implements LogoutHandler {

    private RefreshTokenService refreshTokenService;

    public CustomLogoutHandler(RefreshTokenService refreshTokenService){
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {

        if(Objects.isNull(authentication)) return;

        Long userId = (Long) authentication.getPrincipal();

        refreshTokenService.logoutUser(userId);

    }
}
