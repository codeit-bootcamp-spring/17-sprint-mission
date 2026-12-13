package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BasicChannelService implements ChannelService {
    private final ChannelRepository channelRepository;
    private final ReadStatusRepository readStatusRepository;
    private final MessageRepository messageRepository;

    @Override
    public ChannelDto createPublic(PublicChannelCreateRequest request) {
        Channel channel = channelRepository.save(new Channel(ChannelType.PUBLIC, request.name(), request.description()));
        return toDto(channel);
    }

    @Override
    public ChannelDto createPrivate(PrivateChannelCreateRequest request) {
        // 이름과 설명 없이 저장하고, 참여자마다 ReadStatus를 만듭니다.
        Channel channel = channelRepository.save(new Channel(ChannelType.PRIVATE, null, null));
        for (UUID userId : request.participantIds()) {
            readStatusRepository.save(new ReadStatus(userId, channel.getId(), channel.getCreatedAt()));
        }
        return toDto(channel);
    }

    @Override
    public ChannelDto find(UUID channelId) {
        return toDto(findChannel(channelId));
    }

    @Override
    public List<ChannelDto> findAllByUserId(UUID userId) {

        List<UUID> channelIdLIst = readStatusRepository.findAllByUserId(userId).stream().map(ReadStatus::getChannelId).toList();

        return channelRepository.findAll().stream().filter((Channel channel) -> channel.getType().equals(ChannelType.PUBLIC) || channelIdLIst.contains(channel.getId())).map(this::toDto).toList();
    }

    @Override
    public ChannelDto update(UUID channelId, PublicChannelUpdateRequest request) {

        Channel channel = channelRepository.findById(channelId).orElseThrow(() -> new NoSuchElementException("채널이 없습니다."));
        if(channel.getType().equals(ChannelType.PRIVATE)){
            throw new RuntimeException("PRIVATE 채널입니다.");
        }
        else{
            channel.update(request.newChannelName(),request.newChannelName());
            channelRepository.save(channel);
        }
        return toDto(channel);
    }

    @Override
    public void delete(UUID channelId) {

        findChannel(channelId);
        messageRepository.deleteAllByChannelId(channelId);
        readStatusRepository.deleteAllByChannelId(channelId);
        channelRepository.deleteById(channelId);

    }

    private Channel findChannel(UUID channelId) {
        return channelRepository.findById(channelId)
                .orElseThrow(() -> new NoSuchElementException("채널을 찾을 수 없습니다. id=" + channelId));
    }

    // Channel을 응답 DTO로 바꿉니다. find와 findAllByUserId가 함께 사용합니다.
    private ChannelDto toDto(Channel channel) {
        // 이 채널 메시지 중 생성 시각이 늦은 것의 시각, 메시지가 없으면 null
        Instant lastMessageAt = messageRepository.findAllByChannelId(channel.getId()).stream()
                .map(Message::getCreatedAt)
                .max(Comparator.naturalOrder())
                .orElse(null);
        // PRIVATE이면 이 채널의 ReadStatus를 가진 사용자가 곧 참여자
        List<UUID> participantIds = channel.getType() == ChannelType.PRIVATE
                ? readStatusRepository.findAllByChannelId(channel.getId()).stream().map(ReadStatus::getUserId).toList()
                : List.of();
        return new ChannelDto(channel.getId(), channel.getType(), channel.getName(), channel.getDescription(),
                participantIds, lastMessageAt);
    }
}