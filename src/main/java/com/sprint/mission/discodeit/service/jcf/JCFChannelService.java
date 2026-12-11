package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.*;

/*public class JCFChannelService implements ChannelService {
    private final Map<UUID, Channel> data;

    public JCFChannelService() {
        this.data = new HashMap<>();
    }

    @Override
    public Channel create(Channel.ChannelType channelType, String channelName) {
        Channel channel = new Channel(channelType, channelName);

        data.put(channel.getId(), channel);

        return channel;
    }

    @Override
    public Channel findById(UUID channelId) {

        Channel channel = data.get(channelId);

        if (channel == null)
            throw new NoSuchElementException("채널을 찾을 수 없습니다" + channelId);

        return channel;

    }

    @Override
    public List<Channel> findByAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public Channel update(UUID channelId, String channelName, Channel.ChannelType channelType) {
        Channel channel = findById(channelId);
        channel.update(channelName, channelType);

        return channel;
    }

    @Override
    public void delete(UUID channelId) {
        findById(channelId);

        data.remove(channelId);
    }
}*/
