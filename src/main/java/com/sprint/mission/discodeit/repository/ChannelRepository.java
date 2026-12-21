package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.Channel;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChannelRepository {

    Channel save(Channel channel);
    Optional<Channel> findById(UUID id);
    List<Channel> findAllById(List<UUID> ids);
    List<Channel> findAll();
    void deleteById(UUID id);
}
