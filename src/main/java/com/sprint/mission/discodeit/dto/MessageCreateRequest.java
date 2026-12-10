package com.sprint.mission.discodeit.dto;

import java.util.UUID;

public record MessageCreateRequest(String content, UUID ChannelId, UUID authorId) {
}
