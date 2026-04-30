package io.github.artsobol.tasktimetrackerapi.feature.timerecord.entity;

import io.github.artsobol.tasktimetrackerapi.feature.task.entity.Task;
import io.github.artsobol.tasktimetrackerapi.feature.user.entity.User;

import java.time.Instant;

public class TimeRecord {
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
        this.userId = user == null ? null : user.getId();
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
        this.taskId = task == null ? null : task.getId();
    }

    public Long getTaskId() {
        return taskId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    private Long id;

    private User user;

    private Long userId;

    private Task task;

    private Long taskId;

    private Instant startTime;

    private Instant endTime;

    private String description;

    private Instant createdAt;

    private Instant updatedAt;

    protected TimeRecord() {}

    public static TimeRecord create(User user, Task task, Instant startTime, Instant endTime, String description) {
        TimeRecord entity = new TimeRecord();
        entity.user = user;
        entity.userId = user == null ? null : user.getId();

        entity.task = task;
        entity.taskId = task == null ? null : task.getId();
        entity.startTime = startTime;
        entity.endTime = endTime;
        entity.description = description;

        return entity;
    }
}

