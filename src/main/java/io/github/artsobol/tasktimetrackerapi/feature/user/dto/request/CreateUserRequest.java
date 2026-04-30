package io.github.artsobol.tasktimetrackerapi.feature.user.dto.request;

public record CreateUserRequest(
        String username,
        String email,
        String passwordHash
) {
}
