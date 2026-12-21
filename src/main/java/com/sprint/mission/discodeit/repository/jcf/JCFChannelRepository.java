package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@ConditionalOnProperty(prefix = "discodeit.repository", name = "type", havingValue = "jcf", matchIfMissing = true)
public class JCFChannelRepository implements ChannelRepository {
// --- Fields ---
    private final Map<UUID, Channel> data = new HashMap<>();

// --- ChannelRepository Implementation ---
    @Override
    public Channel save(Channel channel) {
        ValidationUtils.requireNonNull(channel, "channel");

        data.put(channel.getId(), channel);
        return channel;
    }

    @Override
    public Optional<Channel> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<Channel> findAllById(List<UUID> ids) {
        ValidationUtils.requireNonNull(ids, "ids");

        return ids.stream()
                .map(this::findById)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public List<Channel> findAll() {
        return data.values().stream().toList();
    }

    @Override
    public void deleteById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        data.remove(id);
    }
}
