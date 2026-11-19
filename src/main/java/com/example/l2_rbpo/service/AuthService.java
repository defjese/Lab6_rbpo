package com.example.l2_rbpo.service;

import com.example.l2_rbpo.dto.LoginRequest;
import com.example.l2_rbpo.dto.TokenPairResponse;
import com.example.l2_rbpo.dto.UserCreateRequest;
import com.example.l2_rbpo.entity.User;
import com.example.l2_rbpo.entity.UserStatus;
import com.example.l2_rbpo.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       UserService userService,
                       TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.tokenService = tokenService;
    }

    @Transactional
    public TokenPairResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(this::badCredentials);

        boolean passwordOk = passwordEncoder.matches(request.password(), user.getPasswordHash());
        if (!passwordOk || user.getStatus() == UserStatus.BLOCKED) {
            throw badCredentials();
        }

        return tokenService.issuePair(user.getUsername(), request.deviceId());
    }

    @Transactional
    public TokenPairResponse register(UserCreateRequest request) {
        User user = userService.register(request);
        return tokenService.issuePair(user.getUsername(), null);
    }

    private ResponseStatusException badCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
    }
}