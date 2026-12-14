package com.sprint.mission.discodeit.dto;

import java.time.Instant;
import java.util.UUID;

public record UserStatusDto(
        UUID id,
        Instant createdAt,
        Instant updateAt,
        UUID userId,
        Instant lastActiveAt,
        boolean isOnline

) {
}
