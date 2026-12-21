package com.sprint.mission.discodeit.dto.response;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import java.time.Instant;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message
) {
    public static ErrorResponse of(HttpStatusCode statusCode, String message) {
        HttpStatus httpStatus = HttpStatus.valueOf(statusCode.value());
        return new ErrorResponse(
                Instant.now(),
                httpStatus.value(),           // 404
                httpStatus.getReasonPhrase(), // "Not Found"
                message                       // "User를 찾을 수 없습니다. id=…"
        );
    }
}