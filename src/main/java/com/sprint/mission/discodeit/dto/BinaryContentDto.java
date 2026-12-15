package com.sprint.mission.discodeit.dto;

import java.time.Instant;

public record BinaryContentDto(
        String fileName,
        String contentType,
        byte[] bytes,
        Instant createdAt
) {
}
