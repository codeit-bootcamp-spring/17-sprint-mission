package com.sprint.mission.discodeit.dto;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.UUID;

public record ReadStatusDto(

        UUID id,

        Instant createdAt,

        Instant updatedAt,

        UUID userId,

        UUID channelId,

        @Nullable
        Instant lastReadAt
) {
}
