package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
@Service
public class BasicChannelService implements ChannelService {
    private final ChannelRepository channelRepository;

    public BasicChannelService(ChannelRepository channelRepository) {
        this.channelRepository = channelRepository;
    }
    @Override
    public Channel create(Channel.ChannelType type, String name, String description) {
        Channel channel = new Channel(type, name, description);
        return channelRepository.save(channel);
    }
    // 채널 id는 new Channel 만들때 자동 생성
    @Override
    public Channel find(UUID channelId) {
        return channelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("채널을 찾을 수 없습니다. id= " + channelId ));
    }
    @Override
    public List<Channel> findAll() {
        return channelRepository.findAll();
    }
    @Override
    public Channel update(UUID channelId, Channel.ChannelType type, String name, String description) {
        Channel channel = find(channelId);
        channel.update(type, name, description);
        return channelRepository.save(channel);
    }
    @Override
    public void delete(UUID channelId) {
        if (!channelRepository.existsById(channelId)) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id= " + channelId);
        }
        channelRepository.deleteById(channelId);
    }
}
