package io.github.artsobol.tasktimetrackerapi.feature.auth.auth.dto.request;

public record SessionMetadata(
        String ipAddress,
        String userAgent,
        String deviceName
) {
}
