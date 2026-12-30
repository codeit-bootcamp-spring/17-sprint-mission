package com.sprint.mission.discodeit.dto;

import com.sprint.mission.discodeit.entity.ChannelType;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChannelDto(

        UUID id,

        ChannelType type,

        @Nullable
        String name,

        @Nullable
        String description,

        List<UUID> participantIds,

        @Nullable
        Instant lastMessageAt
) {
}
