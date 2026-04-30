package io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.entity;

import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.dto.request.CreateRefreshTokenRequest;
import io.github.artsobol.tasktimetrackerapi.feature.user.entity.User;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

    private Long id;
    private String tokenHash;
    private User user;
    private Long userId;
    private Instant expiresAt;
    private Instant revokedAt;
    private RevokedReason revokedReason;
    private Long replaceById;
    private UUID sessionId;
    private String ipAddress;
    private String userAgent;
    private String deviceName;
    private Instant createdAt;
    private Instant lastUsedAt;

    public static RefreshToken create(CreateRefreshTokenRequest request, String tokenHash, Instant expiresAt) {
        RefreshToken entity = new RefreshToken();
        entity.tokenHash = Objects.requireNonNull(tokenHash, "Token hash is null");
        entity.expiresAt = Objects.requireNonNull(expiresAt, "ExpiresAt is null");
        entity.user = request.user();
        entity.userId = request.user().getId();
        entity.sessionId = request.sessionId();
        entity.ipAddress = request.ipAddress();
        entity.userAgent = request.userAgent();
        entity.deviceName = request.deviceName();
        return entity;
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpiredAt(Instant now) {
        return expiresAt.isBefore(now);
    }

    public void revoke(Instant now, RevokedReason reason) {
        this.revokedAt = now;
        this.revokedReason = reason;
    }

    public void replaceWith(RefreshToken newToken, Instant now) {
        revoke(now, RevokedReason.ROTATED);
        this.replaceById = newToken.id;
    }

    void setId(Long id) {
        this.id = id;
    }

    void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    void setLastUsedAt(Instant lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }
}
