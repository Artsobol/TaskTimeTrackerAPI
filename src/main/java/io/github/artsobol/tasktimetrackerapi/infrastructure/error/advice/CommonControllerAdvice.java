package io.github.artsobol.tasktimetrackerapi.infrastructure.error.advice;

import io.github.artsobol.tasktimetrackerapi.exception.base.BaseException;
import io.github.artsobol.tasktimetrackerapi.infrastructure.error.dto.ErrorResponse;
import io.github.artsobol.tasktimetrackerapi.infrastructure.error.dto.ValidationErrorResponse;
import io.github.artsobol.tasktimetrackerapi.infrastructure.error.dto.ValidationFieldError;
import io.github.artsobol.tasktimetrackerapi.infrastructure.localization.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class CommonControllerAdvice {

    private final MessageService messageService;

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ErrorResponse> handleBaseException(BaseException ex, HttpServletRequest request) {
        HttpStatus status = ex.getStatus();
        String message = messageService.createMessage(ex.getMessageKey(), ex.getMessageArgs());

        ErrorResponse response = getErrorResponse(request, status, ex.getErrorCode(), message);
        log.warn(
                "Request failed: method={}, URI={}, status={}, error code={}",
                request.getMethod(),
                request.getRequestURI(),
                status.value(),
                ex.getErrorCode()
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String message = messageService.createMessage("unexpected.error", null);

        ErrorResponse response = getErrorResponse(request, status, "INTERNAL_SERVER_ERROR", message);
        log.error(
                "Unexpected error: method={}, URI={}, status={}, errorCode={}",
                request.getMethod(),
                request.getRequestURI(),
                500,
                "INTERNAL_SERVER_ERROR",
                ex
        );

        return ResponseEntity.status(status).body(response);
    }

    private static @NonNull ErrorResponse getErrorResponse(
            HttpServletRequest request,
            HttpStatus status,
            String errorCode,
            String message
    ) {
        return new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                errorCode,
                message,
                request.getRequestURI()
        );
    }
}
