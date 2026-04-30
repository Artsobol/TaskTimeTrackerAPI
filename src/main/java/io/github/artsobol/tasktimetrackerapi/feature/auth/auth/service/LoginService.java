package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.service;

import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.request.LoginRequest;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.request.SessionMetadata;
import io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.response.AuthResponse;

public interface LoginService {

    AuthResponse login(LoginRequest request, SessionMetadata meta);
}
