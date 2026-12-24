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
  MessageDto create(
      MessageCreateRequest messageCreateRequest, List<BinaryContentCreateRequest> attachments);

  MessageDto find(UUID messageId);

  List<MessageDto> findAllByChannelId(UUID channelId);

  MessageDto update(
      UUID messageId,
      MessageUpdateRequest messageUpdateRequest,
      List<BinaryContentCreateRequest> attachments);

  void delete(UUID messageId);

  Message findMessage(UUID messageId);
}
