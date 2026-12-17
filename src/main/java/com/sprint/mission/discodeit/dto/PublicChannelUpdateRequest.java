package com.sprint.mission.discodeit.dto;

import jakarta.validation.constraints.NotBlank;

public record PublicChannelUpdateRequest(
        @NotBlank String newName,
        @NotBlank String newDescription
) {
}
