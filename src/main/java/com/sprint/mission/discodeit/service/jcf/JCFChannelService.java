package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.service.ChannelService;

import java.util.List;

public class JCFChannelService implements ChannelService {
    private final List<Channel> data;

    public JCFChannelService(List<Channel> data)
    {
        this.data = data;
    }

    @Override
    public Channel create()
    {
        throw new RuntimeException();
    }

    @Override
    public Channel findById()
    {
        throw new RuntimeException();
    }

    @Override
    public List<Channel> findByAll()
    {
        throw new RuntimeException();
    }

    @Override
    public Channel update()
    {
        throw new RuntimeException();
    }

    @Override
    public void delete()
    {

    }
}
