package ru.yandex.practicum.exception;

import jakarta.validation.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@Slf4j
@RestControllerAdvice("ru.yandex.practicum")
public class ErrorHandler {

    private final Environment environment;

    public ErrorHandler(Environment environment) {
        this.environment = environment;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 400
    public ErrorResponse handleMethodArgumentNotValidException(final MethodArgumentNotValidException e) {
        log.warn("Validation error in request: {}", e.getMessage(), e);

        List<String> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> String.format("%s: %s", error.getField(), error.getDefaultMessage()))
                .toList();

        return new ErrorResponse(
                "Validation failed",
                errors.isEmpty() ? e.getMessage() : String.join("; ", errors));
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 400
    public ErrorResponse handleMissingRequestHeaderException(final MissingRequestHeaderException e) {
        log.warn("Missing request header: {}", e.getMessage(), e);
        return new ErrorResponse("Missing required header", e.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND) // 404
    public ErrorResponse handleNotFoundException(final NotFoundException e) {
        log.warn("Resource not found: {}", e.getMessage(), e);
        return new ErrorResponse("Resource not found", e.getMessage());
    }

    @ExceptionHandler(InvalidFileException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 400
    public ErrorResponse handleInvalidFileException(final InvalidFileException e) {
        log.warn("Invalid file: {}", e.getMessage(), e);
        return new ErrorResponse("Invalid file", e.getMessage());
    }

    @ExceptionHandler(FileSizeLimitExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE) // 413
    public ErrorResponse FileSizeLimitExceededException(final FileSizeLimitExceededException e) {
        log.warn("File size limit exceeded: {}", e.getMessage(), e);
        return new ErrorResponse("File size too large", e.getMessage());
    }

    @ExceptionHandler(UnsupportedFileFormatException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 400
    public ErrorResponse handleUnsupportedFileFormatException(final UnsupportedFileFormatException e) {
        log.warn("Unsupported file format: {}", e.getMessage(), e);
        return new ErrorResponse("Unsupported file format", e.getMessage());
    }

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 400
    public ErrorResponse handleValidationException(final ValidationException e) {
        log.warn("Business validation error: {}", e.getMessage(), e);
        return new ErrorResponse("Validation failed", e.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // 500
    public ErrorResponse handleIllegalStateException(final IllegalStateException e) {
        log.error("IllegalStateException occurred in application code", e);

        boolean isDevelopment = environment.acceptsProfiles(Profiles.of("dev", "test"));

        StackTraceElement[] stackTrace = isDevelopment ? e.getStackTrace() : null;

        return new ErrorResponse("Internal server error", e.getMessage(), stackTrace);
    }

    @ExceptionHandler
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // 500
    public ErrorResponse handleThrowable(final RuntimeException e) {
        boolean isDevelopment = environment.acceptsProfiles(Profiles.of("dev", "test"));

        if (isDevelopment) {
            log.warn("Development environment error (detailed stack trace logged)", e);

            return new ErrorResponse(
                    "Internal server error",
                    e.getMessage() != null ? e.getMessage() : "No message"
            );
        } else {
            log.error("Internal server error", e);
            return new ErrorResponse("Internal server error", "An unexpected error occurred");
        }
    }
}