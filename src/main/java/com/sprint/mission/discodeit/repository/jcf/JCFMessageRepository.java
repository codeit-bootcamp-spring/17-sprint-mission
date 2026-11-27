package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.UserService;

import java.util.*;
import java.util.stream.Collectors;

public class JCFMessageRepository implements MessageRepository {
    private final Map<UUID, Message> data;
    private final UserService userService;
    private final ChannelService channelService;

    public JCFMessageRepository(UserService userService, ChannelService channelService){
        data = new HashMap<>();
        this.userService = userService;
        this.channelService = channelService;
    }

    public Message create(UUID userId, UUID channelId, String text){
        userService.findById(userId);
        channelService.findById(channelId);

        Message message = new Message(text, userId, channelId);
        data.put(message.getId(), message);

        return message;
    }

    public Optional<Message> findById(UUID msgId){

        return Optional.ofNullable(data.get(msgId));
    }

    public List<Message> findByChannel(UUID channelId){
        channelService.findById(channelId);

        return data.values().stream()
                .filter(m -> m.getChannelId().equals(channelId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public List<Message> findByUser(UUID userId){
        userService.findById(userId);

        return data.values().stream()
                .filter(m -> m.getUserId().equals(userId))
                .sorted(Comparator.comparing(Message::getCreatedAt))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public void delete(UUID msgId){
        data.remove(msgId);
    }
}
