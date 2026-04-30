package io.github.artsobol.tasktimetrackerapi.feature.timerecord.service;

import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.request.CreateTimeRecordRequest;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.response.TimeRecordResponse;

import java.time.LocalDate;
import java.util.List;

public interface TimeRecordService {

    TimeRecordResponse create(Long userId, Long taskId, CreateTimeRecordRequest request);

    TimeRecordResponse getById(Long id);

    List<TimeRecordResponse> getByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate);
}