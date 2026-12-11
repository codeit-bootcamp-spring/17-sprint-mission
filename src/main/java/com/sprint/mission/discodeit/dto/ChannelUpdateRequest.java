package com.sprint.mission.discodeit.dto;

import jakarta.annotation.Nullable;

import java.util.UUID;

public record ChannelUpdateRequest(UUID channelId, String name, String description) {
}
