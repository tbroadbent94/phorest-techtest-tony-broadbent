package com.phorest.fruitmachine.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(MethodArgumentNotValidException exception) {
        Map<String, List<String>> errors = exception.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.groupingBy(
                        FieldError::getField,
                        Collectors.mapping(FieldError::getDefaultMessage, Collectors.toList())));

        ProblemDetail problemDetail = problemDetail(HttpStatus.BAD_REQUEST, "Invalid request",
                "Request validation failed");
        problemDetail.setProperty("errors", errors);
        return problemDetail;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableMessage(HttpMessageNotReadableException exception) {
        return problemDetail(HttpStatus.BAD_REQUEST, "Malformed request",
                "Request content is malformed or unreadable");
    }

    @ExceptionHandler(InvalidMachineConfigurationException.class)
    public ProblemDetail handleInvalidMachineConfiguration(InvalidMachineConfigurationException exception) {
        return problemDetail(HttpStatus.BAD_REQUEST, "Invalid machine configuration", exception.getMessage());
    }

    @ExceptionHandler(OutstandingFreePlaysException.class)
    public ProblemDetail handleOutstandingFreePlays(OutstandingFreePlaysException exception) {
        return problemDetail(HttpStatus.CONFLICT, "Configuration conflict", exception.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail handleResourceNotFound(NoResourceFoundException exception) {
        return problemDetail(HttpStatus.NOT_FOUND, "Not found", "The requested resource was not found");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail handleMethodNotSupported(HttpRequestMethodNotSupportedException exception) {
        return problemDetail(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed",
                "The request method is not supported for this resource");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpectedException(Exception exception) {
        LOGGER.error("Unexpected API error", exception);
        return problemDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error",
                "An unexpected error occurred");
    }

    private static ProblemDetail problemDetail(HttpStatus status, String title, String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(title);
        return problemDetail;
    }
}
