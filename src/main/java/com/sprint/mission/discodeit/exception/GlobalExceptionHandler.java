package com.sprint.mission.discodeit.exception;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;

@Slf4j
@NullMarked
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

// --- Application Exception ---
    @ExceptionHandler(ApplicationException.class)
    public @Nullable ResponseEntity<Object> handleApplication(ApplicationException ex, WebRequest request) {

        return createErrorResponseEntity(ex.getErrorCode(), ex, request);
    }

// --- Spring MVC Exception ---
    // region ResponseEntityExceptionHandler Override Methods ...
    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        List<ValidationError> details = ex.getBindingResult().getFieldErrors().stream()
                .map(er -> new ValidationError(er.getField(), er.getDefaultMessage()))
                .toList();
        return createErrorResponseEntity(CommonErrorCode.VALIDATION_ERROR, details, ex, headers, status, request);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return createErrorResponseEntity(CommonErrorCode.MALFORMED_REQUEST, ex, headers, status, request);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return createErrorResponseEntity(CommonErrorCode.TYPE_MISMATCH, ex, headers, status, request);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMissingServletRequestPart(MissingServletRequestPartException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return createErrorResponseEntity(CommonErrorCode.MISSING_REQUEST_PART, ex, headers, status, request);
    }

    // endregion

// --- 처리되지 않은 예외 ---
    @ExceptionHandler(Exception.class)
    public @Nullable ResponseEntity<Object> handleUnhandled(Exception ex, WebRequest request) {
        return createErrorResponseEntity(CommonErrorCode.UNHANDLED_EXCEPTION, ex, request);
    }

// --- Private Methods ---
    // region createErrorResponseEntity
    private @Nullable ResponseEntity<Object> createErrorResponseEntity(
            ErrorCode errorCode,
            @Nullable List<ValidationError> details,
            Exception ex,
            @Nullable HttpHeaders headers,
            @Nullable HttpStatusCode status,
            WebRequest request
    ) {
        ErrorResponse errorResponse = new ErrorResponse(errorCode, details);

        HttpHeaders responseHeaders = headers == null ? new HttpHeaders() : HttpHeaders.copyOf(headers);
        responseHeaders.set("X-Error-Type", errorCode.getType());

        HttpStatusCode responseStatus = status == null ? errorCode.getStatus() : status;

        if (responseStatus.is5xxServerError())
            log.error("{}: {}", errorResponse.getCode(), request.getDescription(false), ex);

        return handleExceptionInternal(ex, errorResponse, responseHeaders, responseStatus, request);
    }

    private @Nullable ResponseEntity<Object> createErrorResponseEntity(
            ErrorCode errorCode,
            Exception ex,
            @Nullable HttpHeaders headers,
            @Nullable HttpStatusCode status,
            WebRequest request
    ) {
        return createErrorResponseEntity(errorCode, null, ex, headers, status, request);
    }

    private @Nullable ResponseEntity<Object> createErrorResponseEntity(
            ErrorCode errorCode,
            Exception ex,
            WebRequest request
    ) {
        return createErrorResponseEntity(errorCode, null, ex, null, null, request);
    }
    // endregion
}
