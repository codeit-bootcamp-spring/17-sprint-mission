package com.sprint.mission.discodeit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.Instant;
import java.util.UUID;

public record UserDto(
        @NotNull UUID id,
        @NotNull @PastOrPresent Instant createdAt,
        @NotNull @PastOrPresent Instant updatedAt,
        @NotBlank String username,
        @NotBlank String email,
        @NotNull UUID profileId,
        boolean online
) {
}
