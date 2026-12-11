package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class JCFChannelService implements ChannelService {
    private final List<Channel> data;

    public JCFChannelService(){
        data = new ArrayList<>();
    }


    @Override
    public Channel create(ChannelType type, String name, String description) {
        Channel channel = new Channel(type, name, description);
        data.add(channel);
        return channel;
    }

    @Override
    public Channel find(UUID id) {
        return data.stream()
                .filter(x -> x.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Channel> findAll() {
        return List.copyOf(data);
    }

    @Override
    public void update(UUID id, String name) {
        Channel channel = find(id);
        if(channel != null) channel.updateName(name);
    }

    @Override
    public void delete(UUID id) {
        Channel channel = find(id);
        if(channel !=null) data.remove(channel);
    }

    @Override
    public List<Channel> findByText(String text) {
        return data.stream()
                .filter(x -> x.getName().equals(text))
                .collect(Collectors.toList());
    }
}
