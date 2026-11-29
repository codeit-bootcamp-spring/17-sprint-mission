package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;

import java.nio.file.Path;
import java.util.*;

public class JCFChannelRepository implements ChannelRepository {

    public final Map<UUID, Channel> data;

    public JCFChannelRepository(){
        data = new HashMap<>();
    }

    @Override
    public <T> void save(Path filePath, T data) {

    }

    @Override
    public Channel save(Channel channel) {
        data.put(channel.getId(), channel);
        return channel;
    }

    @Override
    public Channel findById(UUID channelId) {
        return data.get(channelId);
    }

    @Override
    public List<Channel> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public boolean existsById(UUID channelId) {
        return data.containsKey(channelId);
    }

    @Override
    public void deleteById(UUID channelId) {
        data.remove(channelId);
    }
}
