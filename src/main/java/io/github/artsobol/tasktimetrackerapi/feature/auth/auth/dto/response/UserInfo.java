package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.response;

import io.github.artsobol.tasktimetrackerapi.feature.user.entity.Role;

public record UserInfo(
        Long userId,
        String username,
        Role role
) {
}
