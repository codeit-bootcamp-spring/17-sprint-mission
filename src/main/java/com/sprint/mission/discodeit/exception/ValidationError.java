package com.sprint.mission.discodeit.exception;

public record ValidationError(
        String field,
        String reason
) {
}
