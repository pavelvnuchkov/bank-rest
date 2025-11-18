package com.test.Bank_REST.service;

import com.test.Bank_REST.config.jwt.UserPrincipal;
import com.test.Bank_REST.config.jwt.UserPrincipalService;
import com.test.Bank_REST.dto.AuthDto;
import com.test.Bank_REST.repository.UserDataRepository;
import com.test.Bank_REST.util.JwtUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserPrincipalService userPrincipalService;
    private final JwtUtil jwtUtil;

    public AuthService(UserPrincipalService userPrincipalService, JwtUtil jwtUtil) {
        this.userPrincipalService = userPrincipalService;
        this.jwtUtil = jwtUtil;
    }

    public String createJwtToken(AuthDto authDto) {
        return jwtUtil.generateToken(userPrincipalService.loadUserByUsername(authDto.getUsername()));
    }
}
