package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Message;
import java.util.List;
import java.util.UUID;

public interface MessageService {
    Message create(UUID userId, UUID channelId, List<UUID> attachmentIds, String text);
    Message read(UUID id);
    List<Message> readAll();
    void update(UUID id, String text);
    void delete(UUID id);
    List<Message> findByText(String text);
}
