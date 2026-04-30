package io.github.artsobol.tasktimetrackerapi.task.service;

import io.github.artsobol.tasktimetrackerapi.task.entity.Task;

public interface TaskFinder {
    Task getByIdOrThrow(Long id);
}
