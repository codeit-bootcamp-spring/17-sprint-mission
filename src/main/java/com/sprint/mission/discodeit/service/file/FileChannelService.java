package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.util.FileRepository;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class FileChannelService implements ChannelService {
    private final FileRepository<Channel> repository;

    public FileChannelService() {
        this.repository = new FileRepository<Channel>(Paths.get(System.getProperty("user.dir"), "data", "Channels"));
    }

    @Override
    public Channel create(Channel.ChannelType channelType, String channelName){
        Channel channel = new Channel(channelType, channelName);

        repository.save(channel.getChannelId(), channel);

        return channel;
    }

    @Override
    public Channel findById(UUID channelId) {

        if (!repository.isExists(channelId))
            throw new NoSuchElementException("채널을 찾을 수 없습니다" + channelId);

        return repository.findById(channelId);

    }

    @Override
    public List<Channel> findByAll() {

        return repository.findAll();

    }

    @Override
    public Channel update(UUID channelId, String channelName, Channel.ChannelType channelType) {

        Channel channel = findById(channelId);

        channel.update(channelName, channelType);

        repository.save(channelId, channel);

        return channel;

    }

    @Override
    public void delete(UUID channelId) {

        findById(channelId);

        repository.delete(channelId);

    }

}
