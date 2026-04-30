package io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.service;

import io.github.artsobol.tasktimetrackerapi.config.properties.security.SessionProperties;
import io.github.artsobol.tasktimetrackerapi.exception.security.AuthenticationException;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.dto.request.CreateRefreshTokenRequest;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.dto.request.RotateRefreshTokenRequest;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.dto.response.CreatedRefreshToken;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.dto.response.RefreshTokenRotationResult;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.entity.RefreshToken;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.entity.RevokedReason;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenEncoder encoder;
    private final SessionProperties properties;

    @Override
    @Transactional
    public String createRefreshToken(CreateRefreshTokenRequest request) {
        log.info("Creating refresh token userId={}", request.user().getId());
        Long id = request.user().getId();
        long activeSessions = refreshTokenRepository.countActiveSessions(id);
        ensureHasSessions(id, activeSessions);
        CreatedRefreshToken encoded = encoder.create(request);
        refreshTokenRepository.insert(encoded.refreshToken());

        log.info("Refresh token created userId={}", request.user().getId());
        return encoded.rawToken();
    }

    @Override
    @Transactional
    public RefreshTokenRotationResult rotate(RotateRefreshTokenRequest request) {
        log.info("Rotating refresh token");
        if (!StringUtils.hasText(request.rawRefreshToken())) {
            throw new AuthenticationException("auth.refresh.invalid");
        }

        String hash = encoder.hash(request.rawRefreshToken());
        RefreshToken token = refreshTokenRepository.selectByTokenHash(hash);
        if (token == null) {
            throw new AuthenticationException("auth.refresh.invalid");
        }

        if (token.isExpiredAt(Instant.now())) {
            throw new AuthenticationException("auth.refresh.expired");
        }

        if (token.isRevoked()) {
            throw new AuthenticationException("auth.refresh.revoked");
        }

        CreateRefreshTokenRequest refreshTokenRequest = new CreateRefreshTokenRequest(
                token.getUser(),
                token.getSessionId(),
                request.ipAddress(),
                request.userAgent(),
                token.getDeviceName()
        );
        CreatedRefreshToken encoded = encoder.create(refreshTokenRequest);
        RefreshToken newToken = encoded.refreshToken();

        refreshTokenRepository.insert(newToken);
        refreshTokenRepository.revokeById(token.getId(), RevokedReason.ROTATED, newToken.getId());

        log.info("Refresh token rotated");
        return new RefreshTokenRotationResult(token.getUser(), encoded.rawToken(), token.getSessionId());
    }

    @Override
    @Transactional
    public void revoke(String rawRefreshToken) {
        if (!StringUtils.hasText(rawRefreshToken)) {
            log.debug("Logout requested without refresh token");
            return;
        }

        log.info("Revoking refresh token");
        String hash = encoder.hash(rawRefreshToken);
        RefreshToken token = refreshTokenRepository.selectByTokenHash(hash);
        if (token != null) {
            refreshTokenRepository.revokeById(token.getId(), RevokedReason.LOGOUT, null);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isSessionActive(Long userId, UUID sessionId) {
        return refreshTokenRepository.countActiveByUserIdAndSessionId(userId, sessionId) > 0;
    }

    private void ensureHasSessions(Long userId, long sessionsCount) {
        if (sessionsCount >= properties.maxSessions()) {
            log.info("User: {} has too many active sessions={}, revoking oldest one", userId, sessionsCount);
            List<RefreshToken> activeTokens = refreshTokenRepository.findActiveByUserId(userId);
            if (!activeTokens.isEmpty()) {
                RefreshToken token = activeTokens.get(0);
                refreshTokenRepository.revokeById(token.getId(), RevokedReason.ROTATED, null);
            }
        }
    }
}
