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
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class BasicChannelService implements ChannelService {
    private final ChannelRepository channelRepository;
    private final ReadStatusRepository readStatusRepository;
    private final MessageRepository messageRepository;

    @Override
    public ChannelDto createPublic(PublicChannelCreateRequest request) {
        Channel channel = channelRepository.save(new Channel(
                ChannelType.PUBLIC, request.name(), request.description(), Instant.now()
        ));

        return new ChannelDto(channel.getId(), channel.getType(),
                channel.getName(), channel.getDescription(), List.of(), null);
    }

    @Override
    public ChannelDto createPrivate(PrivateChannelCreateRequest request) {
        List<UUID> participantIds = request.participantIds().stream().distinct().toList();
        Instant now = Instant.now();

        Channel channel = channelRepository.save(
                new Channel(ChannelType.PRIVATE, null, null, now)
        );

        for (UUID userId : participantIds) {
            readStatusRepository.save(new ReadStatus(userId, channel.getId(), now, now));
        }

        return new ChannelDto(channel.getId(), channel.getType(),
                channel.getName(), channel.getDescription(), participantIds, null);
    }

    @Override
    public ChannelDto find(UUID id) {
        Channel channel = channelRepository.findById(id);
        if (channel == null) {
            throw new NoSuchElementException("유효하지 않은 id");
        }
        return toDto(channel);
    }

    @Override
    public List<ChannelDto> findAllByUserId(UUID userId) {
        Set<UUID> joinedChannelIds = readStatusRepository.findAllByUserId(userId).stream()
                .map(ReadStatus::getChannelId)
                .collect(Collectors.toSet());

        return channelRepository.findAll().stream()
                .filter(channel -> channel.getType() == ChannelType.PUBLIC
                        || joinedChannelIds.contains(channel.getId()))
                .map(this::toDto)
                .toList();
    }

    @Override
    public ChannelDto update(UUID id, PublicChannelUpdateRequest request) {
        Channel channel = channelRepository.findById(id);
        if (channel == null) {
            throw new NoSuchElementException("유효하지 않은 id");
        }
        if (channel.getType() == ChannelType.PRIVATE) {
            throw new IllegalArgumentException("PRIVATE 채널은 수정할 수 없습니다.");
        }

        Channel updated = channel.update(
                channel.getType(), request.newName(), request.newDescription(), Instant.now()
        );
        return toDto(channelRepository.save(updated));
    }

    @Override
    public void delete(UUID id) {
        Channel channel = channelRepository.findById(id);
        if (channel == null) {
            throw new NoSuchElementException("유효하지 않은 id");
        }

        messageRepository.findAllByChannelId(id)
                .forEach(message -> messageRepository.delete(message.getId()));

        readStatusRepository.findAllByChannelId(id)
                .forEach(status -> readStatusRepository.deleteById(status.getId()));

        channelRepository.delete(id);
    }

    private ChannelDto toDto(Channel channel) {
        UUID channelId = channel.getId();

        List<UUID> participantIds = List.of();
        if (channel.getType() == ChannelType.PRIVATE) {
            participantIds = readStatusRepository.findAllByChannelId(channelId).stream()
                    .map(ReadStatus::getUserId)
                    .toList();
        }

        Instant lastMessageAt = messageRepository.findAllByChannelId(channelId).stream()
                .map(Message::getCreatedAt)
                .max(Comparator.naturalOrder())
                .orElse(null);

        return new ChannelDto(channelId, channel.getType(), channel.getName(),
                channel.getDescription(), participantIds, lastMessageAt);
    }
}
