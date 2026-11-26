package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Channel;

import java.util.List;

public interface ChannelService {
    Channel create();

    Channel findById();

    List<Channel> findByAll();

    Channel update();

    void delete();
}
