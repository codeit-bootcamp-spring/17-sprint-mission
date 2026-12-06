package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.List;
import java.util.UUID;

public class BasicChannelService implements ChannelService {
    private final ChannelRepository userRepository;

    public BasicChannelService(ChannelRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Channel create(ChannelType type, String name, String description) {
        Channel channel = new Channel(type, name, description);
        return userRepository.save(channel);
    }

    @Override
    public Channel find(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId));
    }

    @Override
    public List<Channel> findAll() {
        return userRepository.findAll();
    }

    @Override
    public Channel update(UUID id, String name, String description) {
        Channel channel = find(id);
        channel.update(name, description);
        return userRepository.save(channel);
    }

    @Override
    public void delete(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + userId);
        }
        userRepository.deleteById(userId);
    }
}