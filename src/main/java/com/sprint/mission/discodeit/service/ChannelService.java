package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Channel;

import java.util.List;
import java.util.UUID;

public interface ChannelService {
    Channel create(Channel.ChannelType channelType, String channelName);

    Channel findById(UUID channelId);

    List<Channel> findByAll();

    Channel update(UUID channelId, String channelName, Channel.ChannelType channelType);

    void delete(UUID channelId);
}
