package io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.response;

import io.github.artsobol.tasktimetrackerapi.feature.task.dto.response.TaskResponse;
import io.github.artsobol.tasktimetrackerapi.feature.user.dto.response.UserResponse;

import java.time.Instant;

public record TimeRecordResponse(
    Long id,
    TaskResponse task,
    UserResponse user,
    String description,
    Instant startTime,
    Instant endTime,
    Instant createdAt
) {

}
