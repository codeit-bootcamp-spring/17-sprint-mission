package com.sprint.mission.discodeit.dto;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MessageDto(
        @NotNull UUID id,
        @NotNull @PastOrPresent Instant createdAt,
        @NotNull @PastOrPresent Instant updatedAt,

        @NotEmpty String content,
        @NotNull UUID authorId,
        @NotNull UUID channelId,

        @Nullable List<UUID> attachmentIds
) {
}
