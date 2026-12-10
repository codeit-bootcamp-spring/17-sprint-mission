package com.sprint.mission.discodeit.dto;

import com.sprint.mission.discodeit.entity.Channel;

import java.util.List;
import java.util.UUID;

public record PublicChannelCreateRequest(
        Channel.ChannelType channelType,
        String channelName,
        List<UUID> particpantIds
) {
}
