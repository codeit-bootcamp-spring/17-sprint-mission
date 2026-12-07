package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Message;

import java.util.List;
import java.util.UUID;


public interface MessageService {
    Message create(String content, UUID channelId, UUID authorId); //생성
    Message find(UUID id);
    List<Message> findAll();
    Message update (UUID id, String content);
    //여기서 id 는 채널 고유의 id 이고 수정이 목적이 아니라 어떤 채널을 찾기 위한 대상
    void delete(UUID id);
}
