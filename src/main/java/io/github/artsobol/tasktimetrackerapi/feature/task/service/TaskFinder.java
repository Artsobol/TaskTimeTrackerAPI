package io.github.artsobol.tasktimetrackerapi.feature.task.service;

import io.github.artsobol.tasktimetrackerapi.feature.task.entity.Task;

public interface TaskFinder {
    Task getByIdOrThrow(Long id);
}
