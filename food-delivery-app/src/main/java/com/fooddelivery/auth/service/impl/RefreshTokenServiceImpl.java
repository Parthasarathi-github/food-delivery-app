package com.fooddelivery.auth.service.impl;

import com.fooddelivery.auth.Entity.RefreshToken;
import com.fooddelivery.auth.dto.LoginResponse;
import com.fooddelivery.auth.dto.RefreshTokenRequest;
import com.fooddelivery.auth.repository.RefreshTokenRepository;
import com.fooddelivery.auth.service.RefreshTokenService;
import com.fooddelivery.common.security.JwtUtil;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRoleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RefreshTokenServiceImpl implements RefreshTokenService {

    @Value("${jwt.refresh-token-expiration}")
    private Long expiration;

    private RefreshTokenRepository refreshTokenRepository;
    private JwtUtil jwtUtil;
    private UserRoleRepository userRoleRepository;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository,
                                   JwtUtil jwtUtil,
                                   UserRoleRepository userRoleRepository){
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRoleRepository = userRoleRepository;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    @Override
    public String createRefreshToken (User user) {

        refreshTokenRepository.deleteByUser(user);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpirationTime(Instant.now().plus(expiration, ChronoUnit.MINUTES));
        refreshTokenRepository.save(refreshToken);
        return refreshToken.getToken();
    }

    @Transactional
    @Override
    public LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest){
        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(refreshTokenRequest.getRefreshToken())
                .orElseThrow(()->new RuntimeException("Invalid RefreshToken"));

        if(refreshToken.getExpirationTime().isBefore(Instant.now())){
            refreshTokenRepository.delete(refreshToken);
            throw new RuntimeException("Refresh Token Expired");
        }

        User user = refreshToken.getUser();
        List<String> roles = userRoleRepository.findByUser(user)
                .stream()
                .map(userRole -> userRole.getRole().getNames())
                .collect(Collectors.toList());

        String accessToken = jwtUtil.generateToken(user.getId(), user.getEmail(), roles);

        return new LoginResponse(accessToken,refreshToken.getToken());

    }

    @Transactional
    @Override
    public void logoutUser(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

}
