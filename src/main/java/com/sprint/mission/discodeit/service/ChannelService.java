package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Channel;

import java.util.List;
import java.util.UUID;


public interface ChannelService {
    Channel create(Channel.ChannelType type, String name, String description); //생성
    Channel find(UUID id);
    List<Channel> findAll();
    Channel update (UUID id, Channel.ChannelType type, String name, String description);
    //여기서 id 는 채널 고유의 id 이고 수정이 목적이 아니라 어떤 채널을 찾기 위한 대상
    void delete(UUID id);
}
