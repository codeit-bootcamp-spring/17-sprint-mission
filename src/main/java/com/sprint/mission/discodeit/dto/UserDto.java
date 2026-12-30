package com.sprint.mission.discodeit.dto;

import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.UUID;

public record UserDto(

        UUID id,

        Instant createdAt,

        Instant updatedAt,

        String username,

        String email,

        @Nullable
        UUID profileId,

        boolean online
) {
}
