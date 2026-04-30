package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.service;

import io.github.artsobol.tasktimetrackerapi.feature.user.entity.User;

import java.util.UUID;

public interface AccessTokenService {

    String createAccessToken(User user, UUID sessionId);
}
