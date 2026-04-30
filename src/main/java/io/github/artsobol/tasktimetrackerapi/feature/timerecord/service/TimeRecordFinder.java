package io.github.artsobol.tasktimetrackerapi.feature.timerecord.service;

import io.github.artsobol.tasktimetrackerapi.feature.timerecord.entity.TimeRecord;

public interface TimeRecordFinder {

    TimeRecord getByIdOrThrow(Long id);
}