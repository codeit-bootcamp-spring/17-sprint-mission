package com.sprint.mission.discodeit.service.jcf;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JCFChannelService implements ChannelService {
    private final Map<UUID, Channel> data;
    public JCFChannelService(){
        this.data = new HashMap<>();
    }
    @Override
    public Channel create(ChannelType type, String channelName, String description){
        Channel channel = new Channel(type, channelName, description);
        data.put(channel.getId(),channel);
        return channel;
    }

    @Override
    public Channel find(UUID ChannelId){
        Channel channel = data.get(ChannelId);
        if(channel == null) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + ChannelId);
        }
        return channel;
    } // 한건 조회
    @Override
    public List<Channel> findAll() {
        return new ArrayList<>(data.values());
    }
        @Override
        public void delete (UUID ChannelId){
            if (!data.containsKey(ChannelId)) {
                throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + ChannelId);
            }
            data.remove(ChannelId);
        }
    @Override
    public Channel update(UUID ChannelId, ChannelType type, String channelName, String description){
        Channel channel = find(ChannelId);
        channel.update(type, channelName, description);
        data.put(channel.getId(),channel);
        return channel;
    }


    }

