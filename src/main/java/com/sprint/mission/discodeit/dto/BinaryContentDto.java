package com.sprint.mission.discodeit.dto;

import java.time.Instant;

public record BinaryContentDto(
        String fileName,
        byte[] bytes,
        Instant createdAt
) {
}
