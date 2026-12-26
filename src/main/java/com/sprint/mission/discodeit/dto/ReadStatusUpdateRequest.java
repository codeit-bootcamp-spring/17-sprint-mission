package com.sprint.mission.discodeit.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public record ReadStatusUpdateRequest(
        @JsonProperty("newLastReadAt") Instant lastReadAt
) {
}
