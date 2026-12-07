package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;

import java.util.UUID;
import java.util.List;

public interface ChannelService {

    //생성
    Channel create(ChannelType type, String name, String description);
    //조회
    Channel find(UUID channelId);

    List<Channel> findAll();
    //업데이트
    Channel update(
            UUID channelId,
            ChannelType type,
            String name,
            String description
    );
    //삭제
    void delete(UUID channelId);

}
