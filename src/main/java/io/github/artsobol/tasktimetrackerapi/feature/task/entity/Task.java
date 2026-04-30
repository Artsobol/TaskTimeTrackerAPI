package io.github.artsobol.tasktimetrackerapi.feature.task.entity;

import java.time.Instant;

public class Task {

    private Long id;

    private String title;

    private String description;

    private TaskStatus status;

    private Instant createdAt;

    private Instant updatedAt;

    protected Task() {}

    public static Task create(String title, String description) {
        Task entity = new Task();
        entity.changeTitle(title);
        entity.changeDescription(description);
        entity.status = TaskStatus.NEW;

        return entity;
    }

    public void setStatusInProgress() {
        if (TaskStatus.IN_PROGRESS.equals(status)) {
            throw new IllegalArgumentException("status already is in progress");
        }
        status = TaskStatus.IN_PROGRESS;
    }

    public void setStatusDone() {
        if (TaskStatus.DONE.equals(status)) {
            throw new IllegalArgumentException("status already is done");
        }
        status = TaskStatus.DONE;
    }

    public void changeTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title must be not null and not empty");
        }
        this.title = title;
    }

    public void changeDescription(String description) {
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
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
}
