package io.github.artsobol.tasktimetrackerapi.feature.task.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTaskRequest(
        @Size(max = 100, message = "{task.title.size}")
        @NotBlank(message = "{task.title.blank}")
        String title,
        String description
) {
}
