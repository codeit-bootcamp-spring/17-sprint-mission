package com.sprint.mission.discodeit.dto;

import java.util.UUID;

public record MessageCreateRequest(
        String text,
        UUID userId,
        UUID channelId
) {
}
