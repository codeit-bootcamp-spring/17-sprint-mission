package com.sprint.mission.discodeit.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.UUID;

public record ReadStatusCreateRequest(
        @NotNull UUID userId,
        @NotNull UUID channelId,
        @Nullable @PastOrPresent Instant lastReadAt
) {
}
