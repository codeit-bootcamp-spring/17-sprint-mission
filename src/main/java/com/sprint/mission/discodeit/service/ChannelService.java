package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;

import java.util.List;
import java.util.UUID;

public interface ChannelService {
    ChannelDto createPublic(PublicChannelCreateRequest req);
    ChannelDto createPrivate(PrivateChannelCreateRequest req);
    ChannelDto find(UUID id);
    List<ChannelDto> findAll();
    List<ChannelDto> findAllByUserId(UUID userId);
    List<ChannelDto> findAllPublic();
    ChannelDto update(PublicChannelUpdateRequest req, UUID channelId);
    void delete(UUID id);
}
