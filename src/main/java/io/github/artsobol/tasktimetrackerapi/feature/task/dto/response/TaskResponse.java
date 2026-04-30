package io.github.artsobol.tasktimetrackerapi.feature.task.dto.response;

import io.github.artsobol.tasktimetrackerapi.feature.task.entity.TaskStatus;
import lombok.Builder;

import java.time.Instant;

@Builder
public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
