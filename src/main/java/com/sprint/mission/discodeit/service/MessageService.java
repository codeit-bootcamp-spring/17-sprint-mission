package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Message;

import java.util.UUID;
import java.util.List;

public interface MessageService {
    //생성
    Message create(String content, UUID channelId, UUID authorId);
    //조회
    Message find(UUID messageId);
    List<Message> findAll();
    //업데이트
    Message update(UUID messageId, String content);
    //수정
    void delete(UUID messageId);
}
