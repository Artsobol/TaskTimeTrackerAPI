package io.github.artsobol.tasktimetrackerapi.feature.task.service;

import io.github.artsobol.tasktimetrackerapi.exception.http.NotFoundException;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.request.CreateTaskRequest;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.response.TaskResponse;
import io.github.artsobol.tasktimetrackerapi.feature.task.entity.Task;
import io.github.artsobol.tasktimetrackerapi.feature.task.entity.TaskStatus;
import io.github.artsobol.tasktimetrackerapi.feature.task.mapper.TaskMapper;
import io.github.artsobol.tasktimetrackerapi.feature.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class TaskServiceImpl implements TaskService, TaskFinder {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    @Override
    @Transactional
    public TaskResponse create(CreateTaskRequest request) {
        log.info("Creating task taskTitle={}", request.title());
        Task entity = Task.create(request.title(), request.description());
        taskRepository.insert(entity);

        entity = taskRepository.selectById(entity.getId());

        log.info("Task created taskId={} taskTitle={}", entity.getId(), entity.getTitle());
        return taskMapper.toResponse(entity);
    }

    @Override
    public TaskResponse getById(Long taskId) {
        Task entity = getByIdOrThrow(taskId);
        return taskMapper.toResponse(entity);
    }

    @Override
    @Transactional
    public TaskResponse changeToDone(Long taskId) {
        return changeStatus(taskId, TaskStatus.DONE);
    }

    @Override
    @Transactional
    public TaskResponse changeToProgress(Long taskId) {
        return changeStatus(taskId, TaskStatus.IN_PROGRESS);
    }

    private TaskResponse changeStatus(Long taskId, TaskStatus newStatus) {
        Task entity = getByIdOrThrow(taskId);
        log.info("Changing status taskId={} taskStatus={}", entity.getId(), entity.getStatus());

        if (TaskStatus.DONE.equals(newStatus)) {
            entity.setStatusDone();
        } else if (TaskStatus.IN_PROGRESS.equals(newStatus)) {
            entity.setStatusInProgress();
        } else {
            throw new IllegalArgumentException("Unsupported task status: " + newStatus);
        }

        taskRepository.updateStatus(taskId, newStatus.toString());
        entity = taskRepository.selectById(taskId);

        log.info("Status changed taskId={} taskStatus={}", entity.getId(), entity.getStatus());
        return taskMapper.toResponse(entity);
    }

    @Override
    public Task getByIdOrThrow(Long taskId) {
        log.debug("Fetching task by taskId={}", taskId);
        Task entity = taskRepository.selectById(taskId);
        if (entity == null) {
            throw new NotFoundException("task.not.found", taskId);
        }
        return entity;
    }
}
