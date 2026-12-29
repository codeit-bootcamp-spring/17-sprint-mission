package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.Message;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageRepository {
    Message save(Message message);

    List<Message> findAll();

    Optional<Message> findById(UUID id);

    List<Message> findAllByChannelId(UUID channelId);

    List<Message> findByText(String text);

    void deleteById(UUID id);

    void deleteByChannelId(UUID channelId);

    void deleteAll();
}
