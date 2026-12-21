package com.sprint.mission.discodeit.dto;

import com.sprint.mission.discodeit.entity.ChannelType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChannelDto(
        @NotNull UUID id,
        @NotNull ChannelType type,
        @Nullable String name,
        @Nullable String description,
        @Nullable List<@NotNull UUID> participantIds,
        @Nullable @PastOrPresent Instant lastMessageAt
) {
}
