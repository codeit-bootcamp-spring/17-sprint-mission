package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.repository.jcf.JCFChannelRepository;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.*;

public class JCFChannelService implements ChannelService {

    JCFChannelRepository jcfChannelRepository;

    public JCFChannelService(JCFChannelRepository jcfChannelRepository){
        this.jcfChannelRepository = jcfChannelRepository;
    }

    @Override
    public Channel create(ChannelType channelType, String channelName, String channelDesc) {

        Channel channel = new Channel(channelType, channelName, channelDesc);
        jcfChannelRepository.save(channel);

        return channel;
    }

    @Override
    public Channel find(UUID channelId) {

        if (!jcfChannelRepository.existsById(channelId)) {
            System.out.println("채널 조회 실패: id=" + channelId);
            return null;
        }
        Channel channel = jcfChannelRepository.findById(channelId);

        return channel;
    }

    @Override
    public List<Channel> findAll() {
        return jcfChannelRepository.findAll();
    }

    @Override
    public Channel update(UUID channelId, ChannelType channelType, String channelName, String channelDesc) {
        if (!jcfChannelRepository.existsById(channelId)){
            System.out.println("채널 수정 실패: id=" + channelId);
            return null;
        }
        Channel channel = find(channelId);
        channel.setChannelType(channelType);
        channel.setChannelName(channelName);
        channel.setChannelDesc(channelDesc);
        channel = jcfChannelRepository.save(channel);

        return channel;
    }

    @Override
    public void delete(UUID channelId) {

        if (!jcfChannelRepository.existsById(channelId)){
            System.out.println("채널 삭제 실패: id=" + channelId);
            return;
        }
        jcfChannelRepository.deleteById(channelId);
    }
}
