package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.Message;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageRepository {
    Message create(UUID userId, UUID channelId, String text);

    Optional<Message> findById(UUID msgId);

    List<Message> findByChannel(UUID channelId);

    List<Message> findByUser(UUID userId);

    void delete(UUID msgId);
}
