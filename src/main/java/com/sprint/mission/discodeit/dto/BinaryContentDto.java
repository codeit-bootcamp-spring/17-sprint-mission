package com.sprint.mission.discodeit.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.Instant;
import java.util.UUID;

public record BinaryContentDto(
        @NotNull UUID id,
        @NotNull @PastOrPresent Instant createdAt,
        @NotBlank String fileName,
        @NotBlank String contentType,
        @NotEmpty byte[] bytes
) {
}
