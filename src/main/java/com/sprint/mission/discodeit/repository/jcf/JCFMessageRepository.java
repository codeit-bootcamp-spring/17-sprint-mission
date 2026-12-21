package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@ConditionalOnProperty(prefix = "discodeit.repository", name = "type", havingValue = "jcf", matchIfMissing = true)
public class JCFMessageRepository implements MessageRepository {
// --- Fields ---
    private final Map<UUID, Message> data = new HashMap<>();

// --- MessageRepository Implementation ---
    @Override
    public Message save(Message message) {
        ValidationUtils.requireNonNull(message, "message");

        data.put(message.getId(), message);
        return message;
    }

    @Override
    public Optional<Message> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Message> findAllById(List<UUID> ids) {
        ValidationUtils.requireNonNull(ids, "ids");

        return ids.stream()
                .map(this::findById)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public List<Message> findAll() {
        return data.values().stream().toList();
    }

    @Override
    public void deleteById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        data.remove(id);
    }

    @Override
    public List<Message> findAllByChannelId(UUID channelId) {
        ValidationUtils.requireNonNull(channelId, "channelId");

        return findAll().stream()
                .filter(message -> channelId.equals(message.getChannelId()))
                .toList();
    }
}
