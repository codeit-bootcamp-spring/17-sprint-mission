package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;


public class JCFMessageService implements MessageService {
    private final Map<UUID, Message> data;

    private final UserService userService;
    private final ChannelService channelService;

    public JCFMessageService(UserService userService, ChannelService channelService) {
        this.data = new HashMap<>();
        this.userService = userService;
        this.channelService = channelService;
    }
    //생성
    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        channelService.find(channelId); //채널 존재여부 확인
        userService.find(authorId); //사용자 존재여부 확인

        Message message = new Message(content, channelId, authorId);
        data.put(message.getId(), message);

        return message;
    }
    //조회
    @Override
    public Message find(UUID messageId) {
        Message message = data.get(messageId);

        if(message == null) {
            throw new IllegalArgumentException("메세지를 찾을 수 없습니다. id=" + messageId);
        }
        return message;
    }
    @Override
    public List<Message> findAll() {
        return new ArrayList<>(data.values());
    }
    //수정
    @Override
    public Message update(UUID messageId, String content) {
        Message message = find(messageId);
        message.update(content);
        return message;
    }
    //삭제
    @Override
    public void delete(UUID messageId) {
        if (!data.containsKey(messageId)) {
            throw new IllegalArgumentException("메세지를 찾을 수 없습니다. id=" + messageId);
        }
        data.remove(messageId);
    }
}
