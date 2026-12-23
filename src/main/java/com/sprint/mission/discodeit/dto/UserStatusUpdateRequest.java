package com.sprint.mission.discodeit.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.Instant;

public record UserStatusUpdateRequest(
        @NotNull @PastOrPresent Instant newLastActiveAt
) {
}
