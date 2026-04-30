package io.github.artsobol.tasktimetrackerapi.feature.timerecord.service;

import io.github.artsobol.tasktimetrackerapi.exception.http.NotFoundException;
import io.github.artsobol.tasktimetrackerapi.feature.task.entity.Task;
import io.github.artsobol.tasktimetrackerapi.feature.task.service.TaskFinder;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.request.CreateTimeRecordRequest;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.response.TimeRecordResponse;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.entity.TimeRecord;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.mapper.TimeRecordMapper;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.repository.TimeRecordRepository;
import io.github.artsobol.tasktimetrackerapi.feature.user.entity.User;
import io.github.artsobol.tasktimetrackerapi.feature.user.service.UserFinder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TimeRecordServiceImpl Unit Tests")
class TimeRecordServiceImplTest {

    @Mock
    private TimeRecordRepository timeRecordRepository;

    @Mock
    private TimeRecordMapper timeRecordMapper;

    @Mock
    private TaskFinder taskFinder;

    @Mock
    private UserFinder userFinder;

    @InjectMocks
    private TimeRecordServiceImpl timeRecordService;

    private Long userId;
    private Long taskId;

    private User user;
    private Task task;

    private Instant startTime;
    private Instant endTime;
    private String description;

    private CreateTimeRecordRequest createRequest;

    @BeforeEach
    void setUp() {
        userId = 10L;
        taskId = 20L;

        user = mock(User.class);
        lenient().when(user.getId()).thenReturn(userId);

        task = mock(Task.class);
        lenient().when(task.getId()).thenReturn(taskId);

        startTime = Instant.parse("2026-04-29T10:00:00Z");
        endTime = Instant.parse("2026-04-29T11:00:00Z");
        description = "Work log";

        createRequest = new CreateTimeRecordRequest(startTime, endTime, description);
    }

    @Nested
    @DisplayName("create() tests")
    class CreateTests {

        @Test
        @DisplayName("Should create time record successfully")
        void shouldCreateTimeRecordSuccessfully() {
            // Given
            long generatedId = 1L;

            TimeRecord persisted = TimeRecord.create(user, task, startTime, endTime, description);
            persisted.setId(generatedId);
            persisted.setCreatedAt(Instant.parse("2026-04-29T11:05:00Z"));

            TimeRecordResponse expected = new TimeRecordResponse(
                    generatedId,
                    null,
                    null,
                    description,
                    startTime,
                    endTime,
                    persisted.getCreatedAt()
            );

            when(taskFinder.getByIdOrThrow(taskId)).thenReturn(task);
            when(userFinder.findByIdOrThrow(userId)).thenReturn(user);

            when(timeRecordRepository.insert(any(TimeRecord.class))).thenAnswer(inv -> {
                TimeRecord inserted = inv.getArgument(0);
                inserted.setId(generatedId);
                return 1;
            });
            when(timeRecordRepository.selectById(generatedId)).thenReturn(persisted);
            when(timeRecordMapper.toResponse(persisted)).thenReturn(expected);

            // When
            TimeRecordResponse result = timeRecordService.create(userId, taskId, createRequest);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(expected);

            ArgumentCaptor<TimeRecord> captor = ArgumentCaptor.forClass(TimeRecord.class);
            verify(timeRecordRepository).insert(captor.capture());

            TimeRecord insertedEntity = captor.getValue();
            assertThat(insertedEntity.getUser()).isSameAs(user);
            assertThat(insertedEntity.getTask()).isSameAs(task);
            assertThat(insertedEntity.getStartTime()).isEqualTo(startTime);
            assertThat(insertedEntity.getEndTime()).isEqualTo(endTime);
            assertThat(insertedEntity.getDescription()).isEqualTo(description);

            InOrder inOrder = inOrder(timeRecordRepository, timeRecordMapper);
            inOrder.verify(timeRecordRepository).insert(any(TimeRecord.class));
            inOrder.verify(timeRecordRepository).selectById(generatedId);
            inOrder.verify(timeRecordMapper).toResponse(persisted);

            verify(taskFinder).getByIdOrThrow(taskId);
            verify(userFinder).findByIdOrThrow(userId);
            verifyNoMoreInteractions(timeRecordMapper);
        }

        @Test
        @DisplayName("Should propagate NotFoundException when task not found")
        void shouldPropagateNotFoundExceptionWhenTaskNotFound() {
            // Given
            when(taskFinder.getByIdOrThrow(taskId)).thenThrow(new NotFoundException("task.not.found", taskId));

            // When & Then
            assertThatThrownBy(() -> timeRecordService.create(userId, taskId, createRequest))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("task.not.found");

            verify(taskFinder).getByIdOrThrow(taskId);
            verify(userFinder, never()).findByIdOrThrow(anyLong());
            verify(timeRecordRepository, never()).insert(any());
            verify(timeRecordRepository, never()).selectById(any());
            verify(timeRecordMapper, never()).toResponse(any());
        }

        @Test
        @DisplayName("Should propagate NotFoundException when user not found")
        void shouldPropagateNotFoundExceptionWhenUserNotFound() {
            // Given
            when(taskFinder.getByIdOrThrow(taskId)).thenReturn(task);
            when(userFinder.findByIdOrThrow(userId)).thenThrow(new NotFoundException("user.not.found"));

            // When & Then
            assertThatThrownBy(() -> timeRecordService.create(userId, taskId, createRequest))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("user.not.found");

            verify(taskFinder).getByIdOrThrow(taskId);
            verify(userFinder).findByIdOrThrow(userId);
            verify(timeRecordRepository, never()).insert(any());
            verify(timeRecordRepository, never()).selectById(any());
            verify(timeRecordMapper, never()).toResponse(any());
        }
    }

    @Nested
    @DisplayName("getById() tests")
    class GetByIdTests {

        @Test
        @DisplayName("Should return time record when exists")
        void shouldReturnTimeRecordWhenExists() {
            // Given
            long id = 1L;
            TimeRecord entity = TimeRecord.create(user, task, startTime, endTime, description);
            entity.setId(id);

            TimeRecordResponse expected = new TimeRecordResponse(
                    id,
                    null,
                    null,
                    description,
                    startTime,
                    endTime,
                    null
            );

            when(timeRecordRepository.selectById(id)).thenReturn(entity);
            when(timeRecordMapper.toResponse(entity)).thenReturn(expected);

            // When
            TimeRecordResponse result = timeRecordService.getById(id);

            // Then
            assertThat(result).isEqualTo(expected);
            verify(timeRecordRepository).selectById(id);
            verify(timeRecordMapper).toResponse(entity);
        }

        @Test
        @DisplayName("Should throw NotFoundException when time record not found")
        void shouldThrowNotFoundExceptionWhenTimeRecordNotFound() {
            // Given
            long id = 999L;
            when(timeRecordRepository.selectById(id)).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> timeRecordService.getById(id))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("time.record.not.found");

            verify(timeRecordRepository).selectById(id);
            verify(timeRecordMapper, never()).toResponse(any());
        }
    }

    @Nested
    @DisplayName("getByUserIdAndDateRange() tests")
    class GetByUserIdAndDateRangeTests {

        @Test
        @DisplayName("Should return mapped time records for user in range")
        void shouldReturnMappedTimeRecordsForUserInRange() {
            // Given
            LocalDate startDate = LocalDate.parse("2026-04-01");
            LocalDate endDate = LocalDate.parse("2026-04-30");

            TimeRecord r1 = TimeRecord.create(user, task, startTime, endTime, "d1");
            r1.setId(1L);
            TimeRecord r2 = TimeRecord.create(user, task, startTime, endTime, "d2");
            r2.setId(2L);

            TimeRecordResponse resp1 = new TimeRecordResponse(1L, null, null, "d1", startTime, endTime, null);
            TimeRecordResponse resp2 = new TimeRecordResponse(2L, null, null, "d2", startTime, endTime, null);

            when(timeRecordRepository.findByUserIdAndDateRange(userId, startDate, endDate)).thenReturn(List.of(r1, r2));
            when(timeRecordMapper.toResponse(r1)).thenReturn(resp1);
            when(timeRecordMapper.toResponse(r2)).thenReturn(resp2);

            // When
            List<TimeRecordResponse> result = timeRecordService.getByUserIdAndDateRange(userId, startDate, endDate);

            // Then
            assertThat(result).containsExactly(resp1, resp2);

            verify(timeRecordRepository).findByUserIdAndDateRange(userId, startDate, endDate);
            verify(timeRecordMapper).toResponse(r1);
            verify(timeRecordMapper).toResponse(r2);
        }

        @Test
        @DisplayName("Should return empty list when no time records found")
        void shouldReturnEmptyListWhenNoTimeRecordsFound() {
            // Given
            LocalDate startDate = LocalDate.parse("2026-04-01");
            LocalDate endDate = LocalDate.parse("2026-04-30");

            when(timeRecordRepository.findByUserIdAndDateRange(userId, startDate, endDate)).thenReturn(List.of());

            // When
            List<TimeRecordResponse> result = timeRecordService.getByUserIdAndDateRange(userId, startDate, endDate);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEmpty();

            verify(timeRecordRepository).findByUserIdAndDateRange(userId, startDate, endDate);
            verify(timeRecordMapper, never()).toResponse(any());
        }
    }

    @Nested
    @DisplayName("getByIdOrThrow() tests")
    class GetByIdOrThrowTests {

        @Test
        @DisplayName("Should return time record entity when exists")
        void shouldReturnTimeRecordEntityWhenExists() {
            // Given
            long id = 1L;
            TimeRecord entity = TimeRecord.create(user, task, startTime, endTime, description);
            entity.setId(id);

            when(timeRecordRepository.selectById(id)).thenReturn(entity);

            // When
            TimeRecord result = timeRecordService.getByIdOrThrow(id);

            // Then
            assertThat(result).isSameAs(entity);
            verify(timeRecordRepository).selectById(id);
        }

        @Test
        @DisplayName("Should throw NotFoundException when time record entity not found")
        void shouldThrowNotFoundExceptionWhenTimeRecordEntityNotFound() {
            // Given
            long id = 999L;
            when(timeRecordRepository.selectById(id)).thenReturn(null);

            // When & Then
            assertThatThrownBy(() -> timeRecordService.getByIdOrThrow(id))
                    .isInstanceOf(NotFoundException.class)
                    .hasMessageContaining("time.record.not.found");
        }
    }
}

