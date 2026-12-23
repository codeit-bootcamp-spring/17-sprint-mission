package com.sprint.mission.discodeit.dto;

import jakarta.validation.constraints.NotEmpty;

public record MessageUpdateRequest(
        @NotEmpty String newContent
) {
}
