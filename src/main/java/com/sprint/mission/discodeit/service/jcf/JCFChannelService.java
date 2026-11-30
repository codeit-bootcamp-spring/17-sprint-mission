package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.repository.jcf.JCFChannelRepository;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.*;

public class JCFChannelService implements ChannelService {

    JCFChannelRepository jcfChannelRepository;

    @Override
    public Channel create(ChannelType channelType, String channelName, String channelDesc) {

        Channel channel = new Channel(channelType, channelName, channelDesc);
        jcfChannelRepository.data.put(channel.getId(), channel);

        return channel;
    }

    @Override
    public Channel find(UUID channelId) {

        Channel channel = jcfChannelRepository.data.get(channelId);
        try{
            if (channel == null){
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            System.out.println("채널 조회 실패: id=" + channelId);
        }
        return channel;
    }

    @Override
    public List<Channel> findAll() {
        return new ArrayList<>(jcfChannelRepository.data.values());
    }

    @Override
    public Channel update(UUID channelId, ChannelType channelType, String channelName, String channelDesc) {
        Channel channel = find(channelId);
        try{
            if (channel == null)
                throw new IllegalArgumentException();
            channel.update(channelType, channelName, channelDesc);
        } catch (IllegalArgumentException e){
            System.out.println("채널 수정 실패: id=" + channelId);
        }
        return channel;
    }

    @Override
    public void delete(UUID channelId) {
        Channel channel = jcfChannelRepository.data.get(channelId);
        try{
            if (!jcfChannelRepository.data.containsKey(channelId)){
                throw new IllegalArgumentException();
            }
        }
        catch (IllegalArgumentException e){
            System.out.println("채널 삭제 실패: id=" + channelId);
        }
        jcfChannelRepository.data.remove(channelId);
    }
}
