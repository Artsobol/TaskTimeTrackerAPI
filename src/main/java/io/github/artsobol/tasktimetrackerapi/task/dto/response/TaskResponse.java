package io.github.artsobol.tasktimetrackerapi.task.dto.response;

import io.github.artsobol.tasktimetrackerapi.task.entity.TaskStatus;
import java.time.Instant;

public record TaskResponse(
        Long id,
        String title,
        String description,
        TaskStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
