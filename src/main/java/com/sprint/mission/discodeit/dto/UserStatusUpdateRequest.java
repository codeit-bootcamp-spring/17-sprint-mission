package com.sprint.mission.discodeit.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record UserStatusUpdateRequest(
        @JsonProperty("newLastActiveAt") Instant lastActiveAt
) {
}
