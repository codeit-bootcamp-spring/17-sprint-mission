package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;

import java.util.*;

public class JCFMessageService implements MessageService {
    private final Map<UUID, Message> data;
    private final UserService userService;
    private final ChannelService channelService;

    public JCFMessageService(UserService userService, ChannelService channelService) {
        this.data = new HashMap<>();
        this.userService = userService;
        this.channelService = channelService;
    }

    @Override
    public Message create(UUID authorId, UUID channelId, String content) {
        userService.find(authorId);
        channelService.find(channelId);

        Message message = new Message(authorId, channelId, content);
        data.put(message.getId(), message);
        return message;
    }

    @Override
    public Message find(UUID id) {
        Message channel = data.get(id);
        if (channel == null) {
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다." + id);
        }
        return channel;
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
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다." + id);
        }
        data.remove(id);
    }
}
