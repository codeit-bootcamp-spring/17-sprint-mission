package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;
import com.sprint.mission.discodeit.entity.Message;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageService {
    MessageDto create(MessageCreateRequest request, List<BinaryContentCreateRequest> attachment);

    MessageDto find(UUID msgId);

    List<MessageDto> findByChannel(UUID channelId);

    List<MessageDto> findByUser(UUID userId);

    MessageDto update(UUID msgId, MessageUpdateRequest request);

    void delete(UUID msgId);
}
