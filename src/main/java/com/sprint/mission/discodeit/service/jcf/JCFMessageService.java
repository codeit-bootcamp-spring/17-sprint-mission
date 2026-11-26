package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;

import java.util.*;
import java.util.stream.Collectors;

public class JCFMessageService implements MessageService {
    private final Map<UUID, Message> data;
    private final UserService userService;
    private final ChannelService channelService;

    public JCFMessageService(UserService userService, ChannelService channelService)
    {
        data = new HashMap<>();
        this.userService = userService;
        this.channelService = channelService;
    }

    @Override
    public Message create(UUID userId, UUID channelId, String text)
    {
        userService.findById(userId);
        channelService.findById(channelId);

        Message message = new Message(text, userId, channelId);
        message = data.put(message.getId(), message);

        return message;
    }
    @Override
    public Message findById(UUID msgId)
    {
        Message message =  data.get(msgId);

        if (message != null)
            return message;

        throw new NoSuchElementException("메시지를 찾을 수 없습니다" + msgId);
    }
    @Override
    public List<Message> findByChannel(UUID channelId)
    {
        channelService.findById(channelId);

        return data.values().stream()
                .filter(m-> m.getChannelId().equals(channelId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .collect(Collectors.toList());
    }

    public List<Message> findByUser(UUID userId)
    {
        userService.findById(userId);

        return data.values().stream()
                .filter(m -> m.getUserId().equals(userId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .collect(Collectors.toList());
    }

    @Override
    public Message update(UUID msgId, String text)
    {
        Message message = findById(msgId);
        message.update(text);

        return message;
    }
    @Override
    public void delete(UUID msgId)
    {
        findById(msgId);
        data.remove(msgId);
    }
}
