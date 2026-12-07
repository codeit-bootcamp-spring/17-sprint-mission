package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.*;

public class JCFChannelService implements ChannelService {
    private final ChannelRepository channelRepository;

    public JCFChannelService(ChannelRepository channelRepository) {
        this.channelRepository = channelRepository;
    }

    @Override
    public Channel create(Channel.ChannelType channelType, String channelName) {
        Channel channel = new Channel(channelType, channelName);

        return channel;
    }

    @Override
    public Channel findById(UUID channelId) {

        return channelRepository.findById(channelId)
                .orElseThrow(() -> new NoSuchElementException("채널을 찾을 수 없습니다" + channelId));

    }

    @Override
    public List<Channel> findByAll() {
        return channelRepository.findAll();
    }

    @Override
    public Channel update(UUID channelId, String channelName, Channel.ChannelType channelType) {
        Channel channel = findById(channelId);
        channel.update(channelName, channelType);

        channelRepository.save(channel);

        return channel;
    }

    @Override
    public void delete(UUID channelId) {
        findById(channelId);

        channelRepository.delete(channelId);
    }
}
