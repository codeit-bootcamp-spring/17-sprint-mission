package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JCFMessageService implements MessageService{
    private final Map<UUID, Message> data;
    private final UserService userService;
    private final ChannelService channelService;
    public JCFMessageService(UserService userService, ChannelService channelService){
        this.data = new HashMap<>();
        this.userService = userService;
        this.channelService = channelService;
    }
    @Override
    public Message create(UUID channelId,UUID authorId,String content){
        userService.find(authorId);
        channelService.find(channelId);

        Message message = new Message(channelId,authorId,content);
        data.put(message.getId(),message);
        return message;
    }
    @Override
    public Message update(UUID MessageId,String content){
        Message message = find(MessageId);
        message.update(content);
        data.put(message.getId(),message);
        return message;
    }
    @Override
    public Message find(UUID MessageId){
        Message message = data.get(MessageId);
        if(message == null) {
            throw new IllegalArgumentException("메세를 찾을 수 없습니다. id=" + MessageId);
        }
        return message;
    } // 한건 조회
    @Override
    public List<Message> findAll() {
        return new ArrayList<>(data.values());
    }
    @Override
    public void delete (UUID MessageId){
        if (!data.containsKey(MessageId)) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + MessageId);
        }
        data.remove(MessageId);
    }

}

