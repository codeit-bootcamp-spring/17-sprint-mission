package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChannelService {
    ChannelDto createPublic (PublicChannelCreateRequest request);
    ChannelDto createPrivate(PrivateChannelCreateRequest request);

    ChannelDto find(UUID channelId);
    List<ChannelDto> findAllByUserId(UUID userId);;
    ChannelDto update(UUID channelId, PublicChannelUpdateRequest request);
    void delete(UUID channelId);
}
