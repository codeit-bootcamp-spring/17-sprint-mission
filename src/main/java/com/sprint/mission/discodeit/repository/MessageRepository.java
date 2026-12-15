package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.Message;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageRepository {

    Message save(Message message);
    Optional<Message> findById(UUID messageId);
    List<Message> findAll();
    boolean existsById(UUID messageId);
    Message deleteById(UUID messageId);
    List<Message> findAllByChannelId(UUID channelId);
    void deleteAllByChannelId(UUID channelId);
}
