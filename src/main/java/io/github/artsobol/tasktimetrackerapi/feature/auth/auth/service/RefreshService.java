package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.service;

import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.response.AuthResponse;
import io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.dto.request.RotateRefreshTokenRequest;

public interface RefreshService {

    AuthResponse refresh(RotateRefreshTokenRequest request);

    void logout(String rawRefreshToken);
}
