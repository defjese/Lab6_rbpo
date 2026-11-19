package com.example.l2_rbpo.service;

import com.example.l2_rbpo.dto.TokenPairResponse;
import com.example.l2_rbpo.entity.SessionStatus;
import com.example.l2_rbpo.entity.User;
import com.example.l2_rbpo.entity.UserSession;
import com.example.l2_rbpo.entity.UserStatus;
import com.example.l2_rbpo.repository.UserRepository;
import com.example.l2_rbpo.repository.UserSessionRepository;
import com.example.l2_rbpo.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
public class TokenService {

    private final JwtService jwtService;
    private final UserSessionRepository sessionRepository;
    private final UserRepository userRepository;

    public TokenService(JwtService jwtService,
                        UserSessionRepository sessionRepository,
                        UserRepository userRepository) {
        this.jwtService = jwtService;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TokenPairResponse issuePair(String username, String deviceId) {
        return createPair(username, deviceId);
    }

    @Transactional(noRollbackFor = ResponseStatusException.class)
    public TokenPairResponse refresh(String refreshToken) {

        Claims claims;
        try {
            claims = jwtService.validateRefresh(refreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw unauthorized("Invalid refresh token");
        }

        UserSession session = sessionRepository
                .findByRefreshTokenForUpdate(refreshToken)
                .orElseThrow(() -> unauthorized("Session not found"));

        User user = userRepository.findByUsername(session.getUsername())
                .orElseThrow(() -> unauthorized("User not found"));

        if (user.getStatus() == UserStatus.BLOCKED) {
            throw unauthorized("User is blocked");
        }
        if (!claims.getSubject().equals(session.getUsername())) {
            throw unauthorized("Token owner mismatch");
        }

        if (session.getStatus() == SessionStatus.USED) {
            if (session.getRefreshTokenExpiry().isAfter(Instant.now())) {
                session.setStatus(SessionStatus.REVOKED);
                sessionRepository.save(session);
            }
            throw unauthorized("Refresh token already used");
        }

        if (session.getStatus() == SessionStatus.REVOKED) {
            throw unauthorized("Refresh token revoked");
        }

        if (!session.getRefreshTokenExpiry().isAfter(Instant.now())) {
            throw unauthorized("Refresh token expired");
        }

        session.setStatus(SessionStatus.USED);
        return createPair(session.getUsername(), session.getDeviceID());
    }

    private TokenPairResponse createPair(String username, String deviceId) {
        String access = jwtService.createAccessToken(username);
        String refresh = jwtService.createRefreshToken(username);

        UserSession session = new UserSession();
        session.setUsername(username);
        session.setDeviceID(deviceId);
        session.setAccessToken(access);
        session.setRefreshToken(refresh);
        session.setAccessTokenExpiry(jwtService.validateAccess(access).getExpiration().toInstant());
        session.setRefreshTokenExpiry(jwtService.validateRefresh(refresh).getExpiration().toInstant());
        session.setStatus(SessionStatus.ACTIVE);

        sessionRepository.saveAndFlush(session);

        return new TokenPairResponse(access, refresh);
    }

    private ResponseStatusException unauthorized(String message) {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, message);
    }
}