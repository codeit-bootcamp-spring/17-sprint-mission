package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.List;
import java.util.UUID;

public class BasicChannelService implements ChannelService {

    ChannelRepository channelRepository;

    public BasicChannelService(ChannelRepository channelRepository){
        this.channelRepository = channelRepository;
    }

    @Override
    public Channel create(ChannelType channelType, String channelName, String channelDesc) {
        Channel channel = new Channel(channelType, channelName, channelDesc);
        channelRepository.save(channel);

        return channel;
    }

    @Override
    public Channel find(UUID channelId) {
        Channel channel = channelRepository.findById(channelId);
        try{
            if (channel == null){
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e){
            System.out.println("채널 조회 실패: "+e);
            return null;
        }
        return channel;
    }

    @Override
    public List<Channel> findAll() {
        return channelRepository.findAll();
    }

    @Override
    public Channel update(UUID channelId, ChannelType channelType, String channelName, String channelDesc) {

        Channel channel = find(channelId);

        try{
            if (channel == null){
                throw new IllegalArgumentException("채널 조회 실패: " + channelId);
            }

        } catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
            return null;
        }
        channel.setChannelType(channelType);
        channel.setChannelName(channelName);
        channel.setChannelDesc(channelDesc);

        channelRepository.save(channel);
        return channel;
    }

    @Override
    public void delete(UUID channelId) {
        channelRepository.deleteById(channelId);
    }
}
