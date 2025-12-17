package com.fooddelivery.auth.service.impl;

import com.fooddelivery.auth.dto.LoginRequest;
import com.fooddelivery.auth.dto.LoginResponse;
import com.fooddelivery.auth.service.AuthService;
import com.fooddelivery.auth.service.RefreshTokenService;
import com.fooddelivery.common.security.JwtUtil;
import com.fooddelivery.user.entity.User;
import com.fooddelivery.user.repository.UserRepository;
import com.fooddelivery.user.repository.UserRoleRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRoleRepository userRoleRepository;
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           UserRoleRepository userRoleRepository,
                           JwtUtil jwtUtil,
                           RefreshTokenServiceImpl refreshTokenService){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userRoleRepository = userRoleRepository;
        this.jwtUtil = jwtUtil;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public LoginResponse login(LoginRequest loginRequest) {

        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(()-> new RuntimeException("No User Found"));

        if(!passwordEncoder.matches(loginRequest.getPassword(),user.getPassword())){
            throw new RuntimeException("Invalid Credentials");
        }

        List<String> roles = userRoleRepository.findByUser(user)
                .stream()
                .map(userRole -> userRole.getRole().getNames())
                .collect(Collectors.toList());

        String accessToken = jwtUtil.generateToken(user.getId(),user.getEmail(),roles);
        String refreshToken = refreshTokenService.createRefreshToken(user,loginRequest.getDeviceId(),loginRequest.getDeviceName());

        return new LoginResponse(accessToken,refreshToken);

    }
}
