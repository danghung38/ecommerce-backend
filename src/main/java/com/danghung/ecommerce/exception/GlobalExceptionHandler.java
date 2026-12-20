package com.danghung.ecommerce.exception;

import com.danghung.ecommerce.dto.response.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import jakarta.persistence.OptimisticLockException;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppException(
            AppException ex, HttpServletRequest request) {
        return respond(ex.getErrorCode(), ex.getMessage(), request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(HttpServletRequest request) {
        return respond(ErrorCode.UNAUTHENTICATED, null, request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(HttpServletRequest request) {
        return respond(ErrorCode.UNAUTHORIZED, null, request);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiResponse<Void>> handleBinding(
            BindException ex, HttpServletRequest request) {
        ObjectError error =
                !ex.getFieldErrors().isEmpty()
                        ? ex.getFieldErrors().getFirst()
                        : ex.getAllErrors().stream().findFirst().orElse(null);
        if (error instanceof FieldError fieldError && fieldError.isBindingFailure()) {
            return respond(ErrorCode.INVALID_DATA_TYPE, null, request);
        }
        return validation(error, request);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodValidation(
            HandlerMethodValidationException ex, HttpServletRequest request) {
        var error =
                ex.getAllValidationResults().stream()
                        .flatMap(result -> result.getResolvableErrors().stream())
                        .findFirst()
                        .orElse(null);
        return error instanceof ObjectError objectError
                ? validation(objectError, request)
                : validation(error == null ? null : error.getDefaultMessage(), Map.of(), request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {
        return ex.getConstraintViolations().stream()
                .findFirst()
                .map(v ->
                        validation(
                                v.getMessage(),
                                v.getConstraintDescriptor().getAttributes(),
                                request))
                .orElseGet(() -> respond(ErrorCode.INVALID_REQUEST, null, request));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleMaxUploadSize(HttpServletRequest request) {
        return respond(ErrorCode.FILE_TOO_LARGE, null, request);
    }

    @ExceptionHandler({MissingServletRequestPartException.class, MultipartException.class})
    public ResponseEntity<ApiResponse<Void>> handleMultipart(
            Exception ex, HttpServletRequest request) {
        String message =
                ex instanceof MissingServletRequestPartException missing
                        ? "Missing required part: " + missing.getRequestPartName()
                        : "Invalid multipart request";
        return respond(ErrorCode.INVALID_REQUEST, message, request);
    }

    @ExceptionHandler({
        HttpMessageNotReadableException.class,
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestParameterException.class
    })
    public ResponseEntity<ApiResponse<Void>> handleInvalidDataType(HttpServletRequest request) {
        return respond(ErrorCode.INVALID_DATA_TYPE, null, request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(HttpServletRequest request) {
        return respond(ErrorCode.RESOURCE_NOT_FOUND, null, request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataConflict(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        log.warn(
                "Database constraint violation at {}: {}",
                request.getRequestURI(),
                ex.getMostSpecificCause().getMessage());
        return respond(ErrorCode.DATA_CONFLICT, null, request);
    }

    @ExceptionHandler({OptimisticLockingFailureException.class, OptimisticLockException.class})
    public ResponseEntity<ApiResponse<Void>> handleVersionConflict(HttpServletRequest request) {
        return respond(ErrorCode.VERSION_CONFLICT, null, request);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleResponseStatus(
            ResponseStatusException ex, HttpServletRequest request) {
        ErrorCode code =
                switch (ex.getStatusCode().value()) {
                    case 401 -> ErrorCode.UNAUTHENTICATED;
                    case 403 -> ErrorCode.UNAUTHORIZED;
                    case 404 -> ErrorCode.RESOURCE_NOT_FOUND;
                    case 405 -> ErrorCode.METHOD_NOT_ALLOWED;
                    case 409 -> ErrorCode.DATA_CONFLICT;
                    default ->
                            ex.getStatusCode().is5xxServerError()
                                    ? ErrorCode.UNCATEGORIZED_EXCEPTION
                                    : ErrorCode.INVALID_REQUEST;
                };
        String message = ex.getStatusCode().is5xxServerError() ? null : ex.getReason();
        return buildResponse(
                ex.getStatusCode(),
                code.getCode(),
                StringUtils.hasText(message) ? message : code.getMessage(),
                request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(
            Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception at {}", request.getRequestURI(), ex);
        return respond(ErrorCode.UNCATEGORIZED_EXCEPTION, null, request);
    }

    private ResponseEntity<ApiResponse<Void>> validation(
            ObjectError error, HttpServletRequest request) {
        if (error == null) {
            return respond(ErrorCode.INVALID_REQUEST, null, request);
        }
        try {
            ConstraintViolation<?> violation = error.unwrap(ConstraintViolation.class);
            return validation(
                    error.getDefaultMessage(),
                    violation.getConstraintDescriptor().getAttributes(),
                    request);
        } catch (IllegalArgumentException ignored) {
            return validation(error.getDefaultMessage(), Map.of(), request);
        }
    }

    private ResponseEntity<ApiResponse<Void>> validation(
            String rawMessage, Map<String, Object> attributes, HttpServletRequest request) {
        if (!StringUtils.hasText(rawMessage)) {
            return respond(ErrorCode.INVALID_REQUEST, null, request);
        }

        ErrorCode code;
        try {
            code = ErrorCode.valueOf(rawMessage);
        } catch (IllegalArgumentException ignored) {
            return respond(ErrorCode.INVALID_REQUEST, rawMessage, request);
        }

        String message = code.getMessage();
        for (String key : new String[] {"value", "min", "max"}) {
            if (attributes.containsKey(key)) {
                message = message.replace("{" + key + "}", String.valueOf(attributes.get(key)));
            }
        }
        if (code == ErrorCode.INVALID_ENUM_VALUE
                && attributes.get("enumClass") instanceof Class<?> enumClass
                && enumClass.isEnum()) {
            String allowed =
                    Arrays.stream(enumClass.getEnumConstants())
                            .map(v -> ((Enum<?>) v).name())
                            .collect(Collectors.joining(", "));
            message += ". Allowed values: " + allowed;
        }
        if (message.contains("{value}") || message.contains("{min}") || message.contains("{max}")) {
            return respond(ErrorCode.INVALID_REQUEST, null, request);
        }
        return respond(code, message, request);
    }

    private ResponseEntity<ApiResponse<Void>> respond(
            ErrorCode code, String message, HttpServletRequest request) {
        return buildResponse(
                code.getStatusCode(),
                code.getCode(),
                StringUtils.hasText(message) ? message : code.getMessage(),
                request);
    }

    private ResponseEntity<ApiResponse<Void>> buildResponse(
            HttpStatusCode status, int code, String message, HttpServletRequest request) {
        return ResponseEntity.status(status)
                .body(
                        ApiResponse.<Void>builder()
                                .code(code)
                                .message(message)
                                .path(request.getRequestURI())
                                .timestamp(Instant.now())
                                .build());
    }
}
