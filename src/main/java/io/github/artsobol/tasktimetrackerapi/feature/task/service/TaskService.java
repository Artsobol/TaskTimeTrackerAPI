package io.github.artsobol.tasktimetrackerapi.feature.task.service;

import io.github.artsobol.tasktimetrackerapi.feature.task.dto.request.CreateTaskRequest;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.response.TaskResponse;

public interface TaskService {

    TaskResponse create(CreateTaskRequest request);

    TaskResponse getById(Long id);

    TaskResponse changeToDone(Long id);

    TaskResponse changeToProgress(Long id);
}
