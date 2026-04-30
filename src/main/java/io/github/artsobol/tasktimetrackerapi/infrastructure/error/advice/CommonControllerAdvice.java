package io.github.artsobol.tasktimetrackerapi.infrastructure.error.advice;

import io.github.artsobol.tasktimetrackerapi.exception.base.BaseException;
import io.github.artsobol.tasktimetrackerapi.infrastructure.error.dto.ErrorResponse;
import io.github.artsobol.tasktimetrackerapi.infrastructure.error.dto.ValidationErrorResponse;
import io.github.artsobol.tasktimetrackerapi.infrastructure.error.dto.ValidationFieldError;
import io.github.artsobol.tasktimetrackerapi.infrastructure.localization.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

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

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = messageService.createMessage("validation.error", null);
        List<ValidationFieldError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new ValidationFieldError(
                        error.getField(),
                        messageService.resolveValidationMessage(error)
                ))
                .toList();

        ValidationErrorResponse response = new ValidationErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                errors
        );
        log.warn(
                "Request validation failed: method={}, URI={}, status={}, errorsCount={}",
                request.getMethod(),
                request.getRequestURI(),
                status.value(),
                errors.size()
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDeniedException(
            AccessDeniedException ex,
            HttpServletRequest request
    ) {
        HttpStatus status = HttpStatus.FORBIDDEN;
        String message = messageService.createMessage("auth.access.denied", null);

        ErrorResponse response = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                "ACCESS_DENIED",
                message,
                request.getRequestURI()
        );

        log.warn(
                "Access denied: method={}, URI={}, status={}, errorCode={}",
                request.getMethod(),
                request.getRequestURI(),
                status.value(),
                "ACCESS_DENIED"
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ValidationErrorResponse> handleConstraintViolationException(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = messageService.createMessage("validation.error", null);
        List<ValidationFieldError> errors = ex.getConstraintViolations()
                .stream()
                .map(violation -> {
                    String path = violation.getPropertyPath() == null ? "" : violation.getPropertyPath().toString();
                    String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
                    return new ValidationFieldError(field, violation.getMessage());
                })
                .toList();

        ValidationErrorResponse response = new ValidationErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                errors
        );
        log.warn(
                "Request validation failed (constraint violations): method={}, URI={}, status={}, errorsCount={}",
                request.getMethod(),
                request.getRequestURI(),
                status.value(),
                errors.size()
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ValidationErrorResponse> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = messageService.createMessage("validation.error", null);
        String field = ex.getName();
        String errorMessage = messageService.createMessage("validation.type.mismatch", new Object[]{field});

        ValidationErrorResponse response = new ValidationErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                List.of(new ValidationFieldError(field, errorMessage))
        );

        log.warn(
                "Request validation failed (type mismatch): method={}, URI={}, status={}, param={}, value={}",
                request.getMethod(),
                request.getRequestURI(),
                status.value(),
                field,
                ex.getValue()
        );

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ValidationErrorResponse> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException ex,
            HttpServletRequest request
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        String message = messageService.createMessage("validation.error", null);
        String field = ex.getParameterName();
        String errorMessage = messageService.createMessage("validation.param.required", new Object[]{field});

        ValidationErrorResponse response = new ValidationErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI(),
                List.of(new ValidationFieldError(field, errorMessage))
        );

        log.warn(
                "Request validation failed (missing request param): method={}, URI={}, status={}, param={}",
                request.getMethod(),
                request.getRequestURI(),
                status.value(),
                field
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
