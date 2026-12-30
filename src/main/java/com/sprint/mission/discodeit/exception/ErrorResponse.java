package com.sprint.mission.discodeit.exception;

import lombok.Getter;
import org.jspecify.annotations.Nullable;

import java.util.List;

@Getter
public class ErrorResponse {

    private final String code;
    private final String message;
    private final List<ValidationError> details;

    public ErrorResponse(ErrorCode errorCode, @Nullable List<ValidationError> details) {
        this.code = errorCode.name();
        this.message = errorCode.getMessage();
        this.details = details == null ? List.of() : List.copyOf(details);
    }
}
