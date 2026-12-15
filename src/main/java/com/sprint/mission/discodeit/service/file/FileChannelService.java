package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.util.FileRepository;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/*public class FileChannelService implements ChannelService {
        private final ChannelRepository channelRepository;

        public FileChannelService(ChannelRepository channelRepository){
            this.channelRepository = channelRepository;
        }

    @Override
    public Channel create(Channel.ChannelType channelType, String channelName){
        Channel channel = new Channel(channelType, channelName);

        channelRepository.save(channel);

        return channel;
    }

    @Override
    public Channel findById(UUID channelId) {


        return channelRepository.findById(channelId)
                .orElseThrow(() ->new NoSuchElementException("채널을 찾을 수 없습니다" + channelId));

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

}*/
