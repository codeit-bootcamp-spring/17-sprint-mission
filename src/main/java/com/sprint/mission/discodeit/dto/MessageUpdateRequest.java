package com.sprint.mission.discodeit.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MessageUpdateRequest(
        @JsonProperty("newContent") String content
) {
}
