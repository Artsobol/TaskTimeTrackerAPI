package io.github.artsobol.tasktimetrackerapi.feature.timerecord.web;

import io.github.artsobol.tasktimetrackerapi.config.openapi.ProtectedEndpoint;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.request.CreateTimeRecordRequest;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.dto.response.TimeRecordResponse;
import io.github.artsobol.tasktimetrackerapi.feature.timerecord.service.TimeRecordService;
import io.github.artsobol.tasktimetrackerapi.infrastructure.error.dto.ErrorResponse;
import io.github.artsobol.tasktimetrackerapi.infrastructure.error.dto.ValidationErrorResponse;
import io.github.artsobol.tasktimetrackerapi.security.user.UserPrincipal;
import io.github.artsobol.tasktimetrackerapi.utils.UriUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Validated
@RestController
@ProtectedEndpoint
@Tag(name = "TimeRecord User", description = "API for current user's time records")
@RequestMapping("/me/time-records")
@RequiredArgsConstructor
public class UserTimeRecordController {

    private final TimeRecordService timeRecordService;

    @PostMapping("/tasks/{taskId}")
    @Operation(summary = "Create time record for current user on a task")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Time record created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Task not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<TimeRecordResponse> create(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Parameter(description = "Task identifier", example = "1") @PathVariable @Positive Long taskId,
            @RequestBody @Valid CreateTimeRecordRequest request
    ) {
        TimeRecordResponse response = timeRecordService.create(userPrincipal.userId(), taskId, request);
        return ResponseEntity.created(UriUtils.buildLocation(response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Get current user's time records by date range")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Time records found"),
            @ApiResponse(responseCode = "400", description = "Invalid date range",
                    content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public List<TimeRecordResponse> getMyRecordsByDateRange(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Parameter(description = "Start date", example = "2024-01-01", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date", example = "2024-12-31", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return timeRecordService.getByUserIdAndDateRange(userPrincipal.userId(), startDate, endDate);
    }
}