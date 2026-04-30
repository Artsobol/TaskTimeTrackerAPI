package io.github.artsobol.tasktimetrackerapi.feature.task.service;

import io.github.artsobol.tasktimetrackerapi.exception.http.NotFoundException;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.request.CreateTaskRequest;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.response.TaskResponse;
import io.github.artsobol.tasktimetrackerapi.feature.task.entity.Task;
import io.github.artsobol.tasktimetrackerapi.feature.task.entity.TaskStatus;
import io.github.artsobol.tasktimetrackerapi.feature.task.mapper.TaskMapper;
import io.github.artsobol.tasktimetrackerapi.feature.task.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TaskServiceImpl Unit Tests")
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task task;
    private TaskResponse taskResponse;
    private CreateTaskRequest createRequest;

    @BeforeEach
    void setUp() {
        Instant now = Instant.now();

        task = Task.create("Test Task", "Test Description");
        task.setId(1L);
        task.setCreatedAt(now);
        task.setUpdatedAt(now);

        taskResponse = TaskResponse.builder()
                .id(1L)
                .title("Test Task")
                .description("Test Description")
                .status(TaskStatus.NEW)
                .createdAt(now)
                .updatedAt(now)
                .build();

        createRequest = new CreateTaskRequest("Test Task", "Test Description");
    }

    @Nested
    @DisplayName("create() tests")
    class CreateTests {

        @Test
        @DisplayName("Should create task successfully")
        void shouldCreateTaskSuccessfully() {
            // Given
            when(taskRepository.insert(any(Task.class))).thenAnswer(inv -> {
                Task inserted = inv.getArgument(0);
                inserted.setId(1L);
                return 1;
            });
            when(taskRepository.selectById(1L)).thenReturn(task);
            when(taskMapper.toResponse(task)).thenReturn(taskResponse);

            // When
            TaskResponse result = taskService.create(createRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.status()).isEqualTo(TaskStatus.NEW);
            assertThat(result.title()).isEqualTo("Test Task");
            assertThat(result.description()).isEqualTo("Test Description");

            verify(taskRepository).insert(any(Task.class));
            verify(taskRepository).selectById(1L);
            verify(taskMapper).toResponse(task);
        }

        @Test
        @DisplayName("Should create task with null description")
        void shouldCreateTaskWithNullDescription() {
            // Given
            CreateTaskRequest request = new CreateTaskRequest("Test Task", null);
            Task taskWithoutDesc = Task.create("Test Task", null);
            taskWithoutDesc.setId(1L);

            TaskResponse expectedResponse = TaskResponse.builder()
                    .id(1L)
                    .title("Test Task")
                    .description(null)
                    .status(TaskStatus.NEW)
                    .build();

            when(taskRepository.insert(any(Task.class))).thenAnswer(inv -> {
                Task inserted = inv.getArgument(0);
                inserted.setId(1L);
                return 1;
            });
            when(taskRepository.selectById(1L)).thenReturn(taskWithoutDesc);
            when(taskMapper.toResponse(taskWithoutDesc)).thenReturn(expectedResponse);

            // When
            TaskResponse result = taskService.create(request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.description()).isNull();
        }
    }

    @Nested
    @DisplayName("getById() tests")
    class GetByIdTests {

        @Test
        @DisplayName("Should return task when exists")
        void shouldReturnTaskWhenExists() {
            // Given
            when(taskRepository.selectById(1L)).thenReturn(task);
            when(taskMapper.toResponse(task)).thenReturn(taskResponse);

            // When
            TaskResponse result = taskService.getById(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.id()).isEqualTo(1L);
            assertThat(result.title()).isEqualTo("Test Task");

            verify(taskRepository).selectById(1L);
            verify(taskMapper).toResponse(task);
        }

        @Test
        @DisplayName("Should throw NotFoundException when task not found")
        void shouldThrowNotFoundExceptionWhenTaskNotFound() {
            // Given
            when(taskRepository.selectById(999L)).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> taskService.getById(999L))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("task.not.found");

            verify(taskRepository).selectById(999L);
            verify(taskMapper, never()).toResponse(any());
        }
    }

    @Nested
    @DisplayName("changeToDone() tests")
    class ChangeToDoneTests {

        @Test
        @DisplayName("Should change task status to DONE successfully")
        void shouldChangeStatusToDoneSuccessfully() {
            // Given
            Task updatedTask = Task.create("Test Task", "Test Description");
            updatedTask.setId(1L);
            updatedTask.setStatusDone();

            TaskResponse expectedResponse = TaskResponse.builder()
                    .id(1L)
                    .title("Test Task")
                    .description("Test Description")
                    .status(TaskStatus.DONE)
                    .build();

            when(taskRepository.selectById(1L)).thenReturn(task, updatedTask);
            when(taskRepository.updateStatus(1L, TaskStatus.DONE.toString())).thenReturn(1);
            when(taskMapper.toResponse(updatedTask)).thenReturn(expectedResponse);

            // When
            TaskResponse result = taskService.changeToDone(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.status()).isEqualTo(TaskStatus.DONE);

            verify(taskRepository, times(2)).selectById(1L);
            verify(taskRepository).updateStatus(1L, TaskStatus.DONE.toString());
        }

        @Test
        @DisplayName("Should throw NotFoundException when trying to change non-existent task to DONE")
        void shouldThrowNotFoundExceptionWhenTaskNotFoundForDone() {
            // Given
            when(taskRepository.selectById(999L)).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> taskService.changeToDone(999L))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("task.not.found");

            verify(taskRepository, never()).updateStatus(anyLong(), anyString());
        }
    }

    @Nested
    @DisplayName("changeToProgress() tests")
    class ChangeToProgressTests {

        @Test
        @DisplayName("Should change task status to IN_PROGRESS successfully")
        void shouldChangeStatusToInProgressSuccessfully() {
            // Given
            Task updatedTask = Task.create("Test Task", "Test Description");
            updatedTask.setId(1L);
            updatedTask.setStatusInProgress();

            TaskResponse expectedResponse = TaskResponse.builder()
                    .id(1L)
                    .title("Test Task")
                    .description("Test Description")
                    .status(TaskStatus.IN_PROGRESS)
                    .build();

            when(taskRepository.selectById(1L)).thenReturn(task, updatedTask);
            when(taskRepository.updateStatus(1L, TaskStatus.IN_PROGRESS.toString())).thenReturn(1);
            when(taskMapper.toResponse(updatedTask)).thenReturn(expectedResponse);

            // When
            TaskResponse result = taskService.changeToProgress(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.status()).isEqualTo(TaskStatus.IN_PROGRESS);

            verify(taskRepository, times(2)).selectById(1L);
            verify(taskRepository).updateStatus(1L, TaskStatus.IN_PROGRESS.toString());
        }

        @Test
        @DisplayName("Should throw NotFoundException when trying to change non-existent task to IN_PROGRESS")
        void shouldThrowNotFoundExceptionWhenTaskNotFoundForProgress() {
            // Given
            when(taskRepository.selectById(999L)).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> taskService.changeToProgress(999L))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("task.not.found");

            verify(taskRepository, never()).updateStatus(anyLong(), anyString());
        }
    }

    @Nested
    @DisplayName("getByIdOrThrow() tests")
    class GetByIdOrThrowTests {

        @Test
        @DisplayName("Should return task when exists")
        void shouldReturnTaskWhenExists() {
            // Given
            when(taskRepository.selectById(1L)).thenReturn(task);

            // When
            Task result = taskService.getByIdOrThrow(1L);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(1L);
            assertThat(result.getTitle()).isEqualTo("Test Task");
        }

        @Test
        @DisplayName("Should throw NotFoundException when task not found")
        void shouldThrowNotFoundExceptionWhenTaskNotFound() {
            // Given
            when(taskRepository.selectById(999L)).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> taskService.getByIdOrThrow(999L))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("task.not.found");
        }
    }

    @Nested
    @DisplayName("Edge cases tests")
    class EdgeCasesTests {

        @Test
        @DisplayName("Should handle task with empty title")
        void shouldHandleTaskWithEmptyTitle() {
            // Given
            CreateTaskRequest request = new CreateTaskRequest("", "Description");

            // When & Then
            assertThatThrownBy(() -> taskService.create(request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("title must be not null and not empty");

            verify(taskRepository, never()).insert(any(Task.class));
            verify(taskRepository, never()).selectById(anyLong());
            verify(taskMapper, never()).toResponse(any());
        }

        @Test
        @DisplayName("Should handle task with very long title")
        void shouldHandleTaskWithVeryLongTitle() {
            // Given
            String longTitle = "A".repeat(1000);
            CreateTaskRequest request = new CreateTaskRequest(longTitle, "Description");
            Task longTitleTask = Task.create(longTitle, "Description");
            longTitleTask.setId(1L);

            when(taskRepository.insert(any(Task.class))).thenAnswer(inv -> {
                Task inserted = inv.getArgument(0);
                inserted.setId(1L);
                return 1;
            });
            when(taskRepository.selectById(1L)).thenReturn(longTitleTask);
            when(taskMapper.toResponse(longTitleTask)).thenReturn(
                    TaskResponse.builder().id(1L).title(longTitle).build()
            );

            // When
            TaskResponse result = taskService.create(request);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.title()).isEqualTo(longTitle);
        }
    }
}