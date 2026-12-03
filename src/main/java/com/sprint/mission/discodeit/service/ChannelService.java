package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;


import java.util.List;
import java.util.UUID;

public interface ChannelService {
    Channel create(ChannelType type, String channelName, String description);
    Channel find(UUID ChannelId);
    List<Channel> findAll();
    Channel update(UUID ChannelId, ChannelType type, String channelName, String description);
    void delete(UUID ChannelId);

}
