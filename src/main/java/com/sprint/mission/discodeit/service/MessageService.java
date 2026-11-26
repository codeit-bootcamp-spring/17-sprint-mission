package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Message;

import java.util.List;
import java.util.UUID;

public interface MessageService {
    Message create(UUID userId,UUID channelId, String text);

    Message findById(UUID msgId);

    List<Message> findByChannel(UUID channelId);

    List<Message> findByUser(UUID userId);

    Message update(UUID msgId, String text);

    void delete(UUID msgId);
}
