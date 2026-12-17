package com.sprint.mission.discodeit.dto;

import com.sprint.mission.discodeit.entity.ChannelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChannelDto(
        @NotNull UUID id,
        @NotNull ChannelType type,
        @NotBlank String name,
        @NotBlank String description,
        @NotEmpty List<UUID> participantIds,
        @NotNull @PastOrPresent Instant lastMessageAt
) {
}
