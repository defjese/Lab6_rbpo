package com.example.l2_rbpo.controller;

import com.example.l2_rbpo.dto.LoginRequest;
import com.example.l2_rbpo.dto.RefreshRequest;
import com.example.l2_rbpo.dto.TokenPairResponse;
import com.example.l2_rbpo.dto.UserCreateRequest;
import com.example.l2_rbpo.service.AuthService;
import com.example.l2_rbpo.service.TokenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(AuthService authService, TokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public TokenPairResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public TokenPairResponse register(@Valid @RequestBody UserCreateRequest request) {
        return authService.register(request);
    }

    @PostMapping("/refresh")
    public TokenPairResponse refresh(@Valid @RequestBody RefreshRequest request) {
        return tokenService.refresh(request.refreshToken());
    }
}