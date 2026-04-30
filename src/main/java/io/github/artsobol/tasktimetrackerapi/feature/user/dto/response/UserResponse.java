package io.github.artsobol.tasktimetrackerapi.feature.user.dto.response;

import io.github.artsobol.tasktimetrackerapi.feature.user.entity.Role;

public record UserResponse(
        Long id,
        String username,
        Role role
) {
}
