package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class BasicChannelService implements ChannelService {
    private final ChannelRepository channelRepository;

    public BasicChannelService(ChannelRepository channelRepository){
        this.channelRepository = channelRepository;
    }

    @Override
    public Channel create(ChannelType type, String name, String description){
        Channel channel = new Channel(type, name, description);
        return channelRepository.save(channel);
    }

    @Override
    public Channel find(UUID channelId){
        return channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId));
    }

    @Override
    public List<Channel> findAll(){
        return channelRepository.findAll();
    }

    @Override
    public Channel update(UUID channelId, ChannelType type, String name, String description){
        Channel channel = find(channelId);
        channel.update(type, name, description);
        return channelRepository.save(channel);
    }

    @Override
    public void delete(UUID channelId){
        if (!channelRepository.existsById(channelId)){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        channelRepository.deleteById(channelId);
    }
}
