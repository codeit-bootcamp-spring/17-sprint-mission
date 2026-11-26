package com.sprint.mission.discodeit.service.jcf;


import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class JCFChannelService implements ChannelService {
    private final Map<UUID, Channel> data; // (key : id , value: channel) id 로 채널을 바로 찾기위해

    public JCFChannelService() {
        this.data = new HashMap<>();
    }

    @Override
    public Channel create(String type, String name, String description) {
        Channel channel = new Channel(type, name, description);
        data.put(channel.getId(), channel);
        return channel;
    }

    @Override
    public Channel find(UUID Id) {
        Channel channel = data.get(Id);
        if (channel == null) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id= " +Id );
        }
        return channel;
    }

    @Override
    public List<Channel> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public Channel update(UUID Id, String type, String name, String description) {
        Channel channel = find(Id);
        channel.update(type, name, description);
        return channel;
    }
    @Override
    public void delete(UUID Id) {
        if (!data.containsKey(Id)) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id= " + Id);
        }
        data.remove(Id);
    }
}

