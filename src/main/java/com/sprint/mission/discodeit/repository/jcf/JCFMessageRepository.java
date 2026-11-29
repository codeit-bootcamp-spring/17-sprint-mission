package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;

import java.nio.file.Path;
import java.util.*;

public class JCFMessageRepository implements MessageRepository {

    public final Map<UUID, Message> data;

    public JCFMessageRepository(){
        data = new HashMap<>();
    }

    @Override
    public <T> void save(Path filePath, T data) {

    }

    @Override
    public Message save(Message message) {
        data.put(message.getId(), message);
        return message;
    }

    @Override
    public Message findById(UUID messageId) {
        return data.get(messageId);
    }

    @Override
    public List<Message> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public boolean existsById(UUID messageId) {
        return data.containsKey(messageId);
    }

    @Override
    public void deleteById(UUID messageId) {
        data.remove(messageId);
    }
}
