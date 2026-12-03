package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JCFMessageService implements MessageService {
    private final Map<UUID, Message> data; // (key : id , value: message) 메시지 고유 id 로 메시지를 바로 찾기위해
    private final UserService userService;
    private final ChannelService channelService;


    public JCFMessageService(UserService userService, ChannelService channelService) {
        this.data = new HashMap<>();

        this.userService = userService;
        this.channelService = channelService;
    }

    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        // TODO: 심화!

        Channel channel = channelService.find(channelId);
        if (channel == null) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id: " + channelId);
        }

        User user = userService.find(authorId);
        if (user == null) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id " + authorId);
        }

        Message message = new Message(content, channelId, authorId);
        data.put(message.getId(), message);
        return message;
    }

    @Override
    public Message find(UUID id) {
        Message message = data.get(id);
        if (message == null) {
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id= " + id );
        }
        return message;
    }

    @Override
    public List<Message> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public Message update(UUID id, String content) {
        Message message = find(id);
        message.update(content);
        return message;
    }
    @Override
    public void delete(UUID id) {
        if (!data.containsKey(id)) {
            throw new IllegalArgumentException("메시지을 찾을 수 없습니다. id= " + id);
        }
        data.remove(id);
    }
}

