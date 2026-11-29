package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.Channel;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public interface ChannelRepository {

    <T> void save(Path filePath, T data);
    Channel save(Channel channel);
    Channel findById(UUID channelId);
    List<Channel> findAll();
    boolean existsById(UUID channelId);
    void deleteById(UUID channelId);
}
