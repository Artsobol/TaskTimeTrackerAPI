package io.github.artsobol.tasktimetrackerapi.feature.task.web;

import io.github.artsobol.tasktimetrackerapi.config.openapi.ProtectedEndpoint;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.request.CreateTaskRequest;
import io.github.artsobol.tasktimetrackerapi.feature.task.dto.response.TaskResponse;
import io.github.artsobol.tasktimetrackerapi.feature.task.service.TaskService;
import io.github.artsobol.tasktimetrackerapi.infrastructure.error.dto.ErrorResponse;
import io.github.artsobol.tasktimetrackerapi.infrastructure.error.dto.ValidationErrorResponse;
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
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static io.github.artsobol.tasktimetrackerapi.utils.UriUtils.buildLocation;

@Validated
@RestController
@Tag(name = "Task")
@ProtectedEndpoint
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping("/{taskId}")
    @Operation(summary = "Get task by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200"),
            @ApiResponse(responseCode = "404",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public TaskResponse getById(
            @Parameter(description = "Task identifier", example = "1") @PathVariable @Positive Long taskId
    ) {
        return taskService.getById(taskId);
    }

    @PostMapping
    @Operation(summary = "Create task")
    @ApiResponses({
            @ApiResponse(responseCode = "201"),
            @ApiResponse(responseCode = "400",
                    content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    })
    public ResponseEntity<TaskResponse> create(
            @RequestBody @Valid CreateTaskRequest request
    ) {
        TaskResponse response = taskService.create(request);

        return ResponseEntity.created(buildLocation(response.id())).body(response);
    }

    @PatchMapping("/{taskId}/done")
    @Operation(summary = "Change task status to done")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task updated"),
            @ApiResponse(responseCode = "400", description = "Invalid"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden request"),
            @ApiResponse(responseCode = "404", description = "Task not found"),
    })
    public TaskResponse changeStatusToDone(
            @PathVariable @Positive Long taskId

    ) {
        return taskService.changeToDone(taskId);
    }

    @PatchMapping("/{taskId}/progress")
    @Operation(summary = "Change task status to in progress")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Task updated"),
            @ApiResponse(responseCode = "400", description = "Invalid"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden request"),
            @ApiResponse(responseCode = "404", description = "Task not found"),
    })
    public TaskResponse changeStatusToInProgress(
            @PathVariable @Positive Long taskId

    ) {
        return taskService.changeToProgress(taskId);
    }

}
