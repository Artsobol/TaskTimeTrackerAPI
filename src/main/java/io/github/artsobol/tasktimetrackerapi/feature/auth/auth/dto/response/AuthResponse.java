package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.response;

public record AuthResponse(
        String accessToken, String refreshToken, UserInfo user
) {
}
