package com.sprint.mission.discodeit.dto;

import jakarta.validation.constraints.NotBlank;

public record MessageUpdateRequest(
        @NotBlank String newContent
) {
}
