package io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.request;

import io.github.artsobol.tasktimetrackerapi.infrastructure.validation.annotation.ValidTimeRange;
import io.github.artsobol.tasktimetrackerapi.infrastructure.validation.contract.TimeRangeValidation;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.Instant;

@ValidTimeRange
public record CreateTimeRecordRequest(
        @NotNull(message = "{timerecord.startTime.null}")
        @PastOrPresent(message = "{timerecord.startTime.future}")
        Instant startTime,
        @NotNull(message = "{timerecord.endTime.null}")
        @PastOrPresent(message = "{timerecord.endTime.future}")
        Instant endTime,
        @Size(max = 500, message = "{timerecord.description.size}")
        String description
) implements TimeRangeValidation {

}
