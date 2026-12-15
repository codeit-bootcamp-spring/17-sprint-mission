package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface MessageService {
    MessageDto create(MessageCreateRequest req);
    MessageDto find(UUID id);
    List<MessageDto> findAll();
    List<MessageDto> findAllByChannelId(UUID channelId);
    void update(MessageUpdateRequest req);
    void delete(UUID id);
    List<MessageDto> findByText(String text);
}
