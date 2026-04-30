package io.github.artsobol.tasktimetrackerapi.feature.auth.refreshtoken.entity;

public enum RevokedReason {
    LOGOUT,
    ROTATED,
    COMPROMISED,
    ADMIN_REVOKE
}
