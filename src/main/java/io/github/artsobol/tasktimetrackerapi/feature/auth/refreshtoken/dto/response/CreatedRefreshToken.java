package io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.dto.response;

import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.entity.RefreshToken;

public record CreatedRefreshToken(
        String rawToken,
        RefreshToken refreshToken
) {
}
