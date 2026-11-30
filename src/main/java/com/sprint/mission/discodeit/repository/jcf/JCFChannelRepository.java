package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;

import java.util.*;

public class JCFChannelRepository implements ChannelRepository {
    private final Map<UUID, Channel> data;

    public JCFChannelRepository() {
        data = new HashMap<>();
    }


    public Channel save(Channel channel) {
        data.put(channel.getChannelId(), channel);

        return channel;
    }

    public Optional<Channel> findById(UUID channelId) {
        return Optional.ofNullable(data.get(channelId));
    }

    public List<Channel> findAll() {
        return new ArrayList<>(data.values());
    }

    public void delete(UUID channelId) {
        data.remove(channelId);
    }
}
