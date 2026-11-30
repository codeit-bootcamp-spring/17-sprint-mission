package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.repository.file.FileChannelRepository;
import com.sprint.mission.discodeit.service.ChannelService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
        try{
            Channel channel = find(channelId);
            if (channel == null){
                throw new IllegalArgumentException();
            }
            channel.setChannelType(channelType);
            channel.setChannelName(channelName);
            channel.setChannelDesc(channelDesc);

            fileChannelRepository.save(channel);
            return channel;

        } catch (IllegalArgumentException e){
            System.out.println("채널 수정 실패: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void delete(UUID channelId) {
        fileChannelRepository.deleteById(channelId);
    }
}
