package com.sprint.mission.discodeit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import org.jspecify.annotations.Nullable;

import java.time.Instant;
import java.util.UUID;

public record UserDto(
        @NotNull UUID id,
        @NotNull @PastOrPresent Instant createdAt,
        @NotNull @PastOrPresent Instant updatedAt,
        @NotBlank String username,
        @NotBlank String email,
        @Nullable UUID profileId,
        boolean online
) {
}
