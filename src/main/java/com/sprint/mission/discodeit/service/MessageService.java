package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Message;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageUpdateRequest;

import java.util.UUID;
import java.util.List;

public interface MessageService {
    //생성
    Message create(MessageCreateRequest request, List<BinaryContentCreateRequest> attachments);
    //조회
    Message find(UUID messageId);
    List<Message> findAllByChannelId(UUID channelId);
    //업데이트
    Message update(UUID messageId, MessageUpdateRequest request);
    //수정
    void delete(UUID messageId);
}
