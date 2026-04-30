package io.github.artsobol.tasktimetrackerapi.feature.timerecord.repository;

import io.github.artsobol.tasktimetrackerapi.feature.task.entity.Task;
import io.github.artsobol.tasktimetrackerapi.feature.task.repository.TaskRepository;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.entity.TimeRecord;
import io.github.artsobol.tasktimetrackerapi.feature.user.entity.User;
import io.github.artsobol.tasktimetrackerapi.feature.user.repository.UserRepository;
import io.github.artsobol.tasktimetrackerapi.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Transactional
@DisplayName("TimeRecordRepository integration tests")
class TimeRecordRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private TimeRecordRepository timeRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Test
    @DisplayName("insert + selectById should load record with nested user/task")
    void insertAndSelectById_shouldWork() {
        User user = User.create("john", "john@example.com", "hash");
        userRepository.insert(user);

        Task task = Task.create("Task", "Desc");
        taskRepository.insert(task);

        Instant start = Instant.parse("2026-04-10T10:00:00Z");
        Instant end = Instant.parse("2026-04-10T11:00:00Z");
        TimeRecord record = TimeRecord.create(user, task, start, end, "desc");

        int inserted = timeRecordRepository.insert(record);
        assertThat(inserted).isEqualTo(1);
        assertThat(record.getId()).isNotNull();

        TimeRecord loaded = timeRecordRepository.selectById(record.getId());
        assertThat(loaded).isNotNull();
        assertThat(loaded.getUser()).isNotNull();
        assertThat(loaded.getUser().getId()).isEqualTo(user.getId());
        assertThat(loaded.getTask()).isNotNull();
        assertThat(loaded.getTask().getId()).isEqualTo(task.getId());
        assertThat(loaded.getStartTime()).isEqualTo(start);
        assertThat(loaded.getEndTime()).isEqualTo(end);
    }

    @Test
    @DisplayName("findByUserIdAndDateRange should return only records within range")
    void findByUserIdAndDateRange_shouldFilter() {
        User user = User.create("john", "john@example.com", "hash");
        userRepository.insert(user);

        Task task = Task.create("Task", "Desc");
        taskRepository.insert(task);

        // in range
        TimeRecord r1 = TimeRecord.create(
                user,
                task,
                Instant.parse("2026-04-10T10:00:00Z"),
                Instant.parse("2026-04-10T11:00:00Z"),
                "in"
        );
        timeRecordRepository.insert(r1);

        // out of range (starts before startDate)
        TimeRecord r2 = TimeRecord.create(
                user,
                task,
                Instant.parse("2026-03-31T10:00:00Z"),
                Instant.parse("2026-03-31T11:00:00Z"),
                "out"
        );
        timeRecordRepository.insert(r2);

        LocalDate startDate = LocalDate.parse("2026-04-01");
        LocalDate endDate = LocalDate.parse("2026-04-30");

        List<TimeRecord> found = timeRecordRepository.findByUserIdAndDateRange(user.getId(), startDate, endDate);
        assertThat(found).extracting(TimeRecord::getId).contains(r1.getId()).doesNotContain(r2.getId());
    }
}

