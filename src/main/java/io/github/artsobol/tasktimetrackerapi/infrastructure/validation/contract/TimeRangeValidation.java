package io.github.artsobol.tasktimetrackerapi.infrastructure.validation.contract;
import java.time.Instant;

public interface TimeRangeValidation {
    Instant startTime();

    Instant endTime();
}