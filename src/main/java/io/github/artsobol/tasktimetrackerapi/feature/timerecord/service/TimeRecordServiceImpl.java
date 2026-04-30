package io.github.artsobol.tasktimetrackerapi.feature.timerecord.service;

import io.github.artsobol.tasktimetrackerapi.exception.http.NotFoundException;
import io.github.artsobol.tasktimetrackerapi.exception.http.BadRequestException;
import io.github.artsobol.tasktimetrackerapi.feature.task.entity.Task;
import io.github.artsobol.tasktimetrackerapi.feature.task.service.TaskFinder;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.request.CreateTimeRecordRequest;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.response.TimeRecordResponse;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.entity.TimeRecord;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.mapper.TimeRecordMapper;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.repository.TimeRecordRepository;
import io.github.artsobol.tasktimetrackerapi.feature.user.entity.User;
import io.github.artsobol.tasktimetrackerapi.feature.user.service.UserFinder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class TimeRecordServiceImpl implements TimeRecordService, TimeRecordFinder {

    private final TimeRecordRepository timeRecordRepository;
    private final TimeRecordMapper timeRecordMapper;
    private final TaskFinder taskFinder;
    private final UserFinder userFinder;

    @Override
    @Transactional
    public TimeRecordResponse create(Long userId, Long taskId, CreateTimeRecordRequest request) {
        log.info("Creating time record userId={}, taskId={}", userId, taskId);

        Task task = taskFinder.getByIdOrThrow(taskId);
        User user = userFinder.findByIdOrThrow(userId);

        TimeRecord entity = TimeRecord.create(
                user,
                task,
                request.startTime(),
                request.endTime(),
                request.description()
        );
        timeRecordRepository.insert(entity);
        entity = timeRecordRepository.selectById(entity.getId());

        log.info(
                "Time record created id={}, userId={}, taskId={}",
                entity.getId(),
                entity.getUser().getId(),
                entity.getTask().getId()
        );

        return timeRecordMapper.toResponse(entity);
    }

    @Override
    public TimeRecordResponse getById(Long id) {
        TimeRecord entity = getByIdOrThrow(id);
        return timeRecordMapper.toResponse(entity);
    }

    @Override
    public List<TimeRecordResponse> getByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        log.info("Fetching time records userId={}, startDate={}, endDate={}", userId, startDate, endDate);

        List<TimeRecord> records = timeRecordRepository.findByUserIdAndDateRange(userId, startDate, endDate);

        log.info("Found {} time records for userId={}", records.size(), userId);
        return records.stream().map(timeRecordMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public TimeRecord getByIdOrThrow(Long id) {
        log.debug("Fetching time record by id={}", id);
        TimeRecord entity = timeRecordRepository.selectById(id);
        if (entity == null) {
            throw new NotFoundException("time.record.not.found", id);
        }
        return entity;
    }
}