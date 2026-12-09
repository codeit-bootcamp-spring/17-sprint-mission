package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Message;



import java.util.List;
import java.util.UUID;

public interface MessageService {
    Message create(UUID channelId,UUID authorId,String content);
    Message find(UUID MessageId);
    List<Message> findAll();
    Message update(UUID MessageId,String content);
    void delete(UUID MessageId);

}
