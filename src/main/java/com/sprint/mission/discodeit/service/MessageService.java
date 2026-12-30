package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.BinaryContentRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import java.util.List;
import java.util.UUID;

public interface MessageService {
    MessageDto create(MessageCreateRequest req, List<BinaryContentRequest> binaryContentRequests);
    MessageDto find(UUID id);
    List<MessageDto> findAll();
    List<MessageDto> findAllByChannelId(UUID channelId);
    MessageDto update(MessageUpdateRequest req, UUID messageId);
    void delete(UUID id);
    List<MessageDto> findByText(String text);
}
