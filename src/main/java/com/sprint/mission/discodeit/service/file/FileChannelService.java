package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.file.FileChannelRepository;
import com.sprint.mission.discodeit.service.ChannelService;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileChannelService implements ChannelService {

    FileChannelRepository fileChannelRepository = new FileChannelRepository();

    @Override
    public Channel create(ChannelType channelType, String channelName, String channelDesc) {
        Channel channel = new Channel(channelType, channelName, channelDesc);
        return fileChannelRepository.save(channel);
    }

    @Override
    public Channel find(UUID channelId) {
        return fileChannelRepository.findById(channelId)
                .orElseThrow(() -> new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId));
    }
    @Override
    public List<Channel> findAll() {
        return new ArrayList<>(fileChannelRepository.load().values());
    }

    @Override
    public Channel update(UUID channelId, ChannelType channelType, String channelName, String channelDesc) {
        Channel channel = find(channelId);
        if (channel == null){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        channel.update(channelType, channelName, channelDesc);
        fileChannelRepository.save(channel);

        return channel;
    }

    @Override
    public void delete(UUID channelId) {
        if (!fileChannelRepository.existsById(channelId)){
            throw new IllegalArgumentException("채널 삭제 실패: id=" + channelId);
        }
        fileChannelRepository.deleteById(channelId);
    }
}
