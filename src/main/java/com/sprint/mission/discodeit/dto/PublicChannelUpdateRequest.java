package com.sprint.mission.discodeit.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PublicChannelUpdateRequest(
        @JsonProperty("newName") String name,
        @JsonProperty("newDescription") String description
) {
}
