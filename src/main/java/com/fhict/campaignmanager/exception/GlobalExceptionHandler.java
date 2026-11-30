package com.fhict.campaignmanager.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({BadRequestException.class, ConflictException.class, ForbiddenException.class,
            ResourceNotFoundException.class})
    public ProblemDetail handleApiException(IllegalArgumentException exception, HttpServletRequest request) {
        ApiException apiException = (ApiException) exception;
        return problem(apiException.getStatus(), apiException.getType(), exception.getMessage(),
                exception.getMessage(), request);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ProblemDetail handleUnauthorizedException(UnauthorizedException exception,
                                                     HttpServletRequest request) {
        return problem(exception.getStatus(), exception.getType(), "Unauthorized",
                exception.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception,
                                          HttpServletRequest request) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "/problems/validation",
                "Validation failed", "One or more fields are invalid.", request);
        Map<String, String> errors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(error.getField(),
                        error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage()));
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class, ConstraintViolationException.class,
            IllegalArgumentException.class})
    public ProblemDetail handleBadRequest(Exception exception, HttpServletRequest request) {
        String detail = exception instanceof IllegalArgumentException
                ? exception.getMessage()
                : "The request is missing or contains invalid data.";
        return problem(HttpStatus.BAD_REQUEST, "/problems/bad-request",
                "Bad request", detail, request);
    }

    @ExceptionHandler({InsufficientAuthenticationException.class,
            org.springframework.security.core.AuthenticationException.class})
    public ProblemDetail handleUnauthorized(Exception exception, HttpServletRequest request) {
        return problem(HttpStatus.UNAUTHORIZED, "/problems/unauthorized",
                "Unauthorized", "Authentication is required.", request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleForbidden(AccessDeniedException exception, HttpServletRequest request) {
        return problem(HttpStatus.FORBIDDEN, "/problems/forbidden",
                "Forbidden", "You do not have permission to perform this action.", request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail handleNotFound(Exception exception, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "/problems/not-found",
                "Not found", "The requested resource was not found.", request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProblemDetail handleMethodNotAllowed(HttpRequestMethodNotSupportedException exception,
                                                HttpServletRequest request) {
        return problem(HttpStatus.METHOD_NOT_ALLOWED, "/problems/method-not-allowed",
                "Method not allowed", exception.getMessage(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleConflict(DataIntegrityViolationException exception,
                                        HttpServletRequest request) {
        LOGGER.warn("Database constraint violation", exception);
        return problem(HttpStatus.CONFLICT, "/problems/conflict",
                "Conflict", "The request conflicts with existing data.", request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception exception, HttpServletRequest request) {
        LOGGER.error("Unhandled exception for {} {}", request.getMethod(), request.getRequestURI(), exception);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "/problems/internal-server-error",
                "Internal server error", "An unexpected error occurred.", request);
    }

    private ProblemDetail problem(HttpStatus status, String type, String title, String detail,
                                  HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setType(URI.create(type));
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }
}
