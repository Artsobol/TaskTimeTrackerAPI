package io.github.artsobol.tasktimetrackerapi.feature.task.repository;

import io.github.artsobol.tasktimetrackerapi.feature.task.entity.Task;
import io.github.artsobol.tasktimetrackerapi.feature.task.entity.TaskStatus;
import io.github.artsobol.tasktimetrackerapi.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@DisplayName("TaskRepository integration tests")
class TaskRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    @DisplayName("insert + selectById should persist task and generated id")
    void insertAndSelectById_shouldWork() {
        Task task = Task.create("Title", "Desc");

        int inserted = taskRepository.insert(task);
        assertThat(inserted).isEqualTo(1);
        assertThat(task.getId()).isNotNull();

        Task loaded = taskRepository.selectById(task.getId());
        assertThat(loaded).isNotNull();
        assertThat(loaded.getTitle()).isEqualTo("Title");
        assertThat(loaded.getStatus()).isEqualTo(TaskStatus.NEW);
        assertThat(loaded.getCreatedAt()).isNotNull();
        assertThat(loaded.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("updateStatus should change status")
    void updateStatus_shouldChangeStatus() {
        Task task = Task.create("Title", "Desc");
        taskRepository.insert(task);

        int updated = taskRepository.updateStatus(task.getId(), TaskStatus.DONE.toString());
        assertThat(updated).isEqualTo(1);

        Task loaded = taskRepository.selectById(task.getId());
        assertThat(loaded.getStatus()).isEqualTo(TaskStatus.DONE);
    }
}

