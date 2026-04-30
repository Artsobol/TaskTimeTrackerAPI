package io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.dto.response;

import io.github.artsobol.tasktimetrackerapi.feature.user.entity.User;

import java.util.UUID;

public record RefreshTokenRotationResult(
        User user,
        String rawRefreshToken,
        UUID sessionId
) {
}
