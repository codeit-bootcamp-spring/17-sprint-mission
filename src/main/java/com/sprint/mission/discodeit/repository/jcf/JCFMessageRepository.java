package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.UserService;

import java.util.*;
import java.util.stream.Collectors;

public class JCFMessageRepository implements MessageRepository {
    private final Map<UUID, Message> data;


    public JCFMessageRepository() {
        data = new HashMap<>();

    }

    public Message save(Message message) {
        data.put(message.getId(), message);

        return message;
    }

    public Optional<Message> findById(UUID msgId) {
        return Optional.ofNullable(data.get(msgId));
    }

    public List<Message> findAll() {
        return new ArrayList<>(data.values());
    }

    public void delete(UUID msgId) {
        data.remove(msgId);
    }
}
