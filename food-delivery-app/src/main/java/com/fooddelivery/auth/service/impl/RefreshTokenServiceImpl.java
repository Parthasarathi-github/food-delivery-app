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
import org.springframework.security.crypto.password.PasswordEncoder;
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
    private PasswordEncoder passwordEncoder;

    public RefreshTokenServiceImpl(RefreshTokenRepository refreshTokenRepository,
                                   JwtUtil jwtUtil,
                                   UserRoleRepository userRoleRepository,
                                   PasswordEncoder passwordEncoder){
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRoleRepository = userRoleRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @Override
    public String createRefreshToken (User user, String deviceId, String deviceName) {

        String token = UUID.randomUUID().toString();
        String hashToken = passwordEncoder.encode(token);

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setHashToken(hashToken);
        refreshToken.setExpirationTime(Instant.now().plus(expiration, ChronoUnit.MINUTES));
        refreshToken.setDeviceId(deviceId);
        refreshToken.setDeviceName(deviceName);
        refreshTokenRepository.save(refreshToken);
        return refreshToken.getHashToken();
    }

    @Transactional
    @Override
    public LoginResponse refreshToken(RefreshTokenRequest refreshTokenRequest){

        RefreshToken refreshToken = refreshTokenRepository
                .findByHashToken(refreshTokenRequest.getRefreshToken())
                .stream().filter(token-> !token.isRevoked()).findFirst()
                .orElseThrow(()->new RuntimeException("Invalid RefreshToken"));

        if(refreshToken.getExpirationTime().isBefore(Instant.now())){
            refreshToken.setRevoked(true);
            throw new RuntimeException("Refresh Token Expired");
        }

        refreshToken.setRevoked(true);

        User user = refreshToken.getUser();
        List<String> roles = userRoleRepository.findByUser(user)
                .stream()
                .map(userRole -> userRole.getRole().getNames())
                .collect(Collectors.toList());

        String accessToken = jwtUtil.generateToken(user.getId(), user.getEmail(), roles);

        String newRefreshToken = createRefreshToken(user, refreshToken.getDeviceId(), refreshToken.getDeviceName());

        return new LoginResponse(accessToken, newRefreshToken);

    }

    @Transactional
    @Override
    public void logoutDevice(User user, String refreshToken) {

        refreshTokenRepository.findAll()
                .stream()
                .filter(token ->
                        passwordEncoder.matches(refreshToken, token.getHashToken()))
                .findFirst()
                .ifPresent(token -> token.setRevoked(true));
    }

    @Transactional
    @Override
    public void logoutAll(User user) {
        refreshTokenRepository.findByUserAndRevokedFalse(user)
                .forEach(token -> token.setRevoked(true));
    }

    @Transactional
    @Override
    public void logoutUser(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }

}
