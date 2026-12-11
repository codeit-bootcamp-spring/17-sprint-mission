package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.Message;
import java.util.List;
import java.util.UUID;

public interface MessageService {
    Message create(MessageCreateRequest req);
    Message find(UUID id);
    List<Message> findAll();
    List<Message> findAllByChannelId(UUID channelId);
    void update(MessageUpdateRequest req);
    void delete(UUID id);
    List<Message> findByText(String text);
}
