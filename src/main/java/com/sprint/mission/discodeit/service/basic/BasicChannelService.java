package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.status.ReadStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BasicChannelService implements ChannelService {
    private final ChannelRepository channelRepository;
    private final ReadStatusRepository readStatusRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    private Channel findChannel(UUID channelId){

        return channelRepository.findById(channelId)
                .orElseThrow(() -> new NoSuchElementException("채널을 찾을 수 없습니다" + channelId));
    }

    private ChannelDto toDto(Channel channel){
        Instant lastMessageAt = messageRepository.findAllByChannelId(channel.getId()).stream()
                .map(Message::getCreatedAt)
                .max(Comparator.naturalOrder())
                .orElse(null);

        List<UUID> participantIds = channel.getChannelType() == Channel.ChannelType.PRIVATE ?
                readStatusRepository.findAllByChannelId(channel.getId()).stream()
                        .map(ReadStatus::getUserId)
                        .toList() : List.of();


        return new ChannelDto(channel.getId(),channel.getCreatedAt(), channel.getUpdatedAt(), channel.getChannelType(), channel.getChannelName(),
                participantIds, lastMessageAt);
    }

    @Override
    public ChannelDto createPublic(PublicChannelCreateRequest request) {
        Channel channel = new Channel(Channel.ChannelType.PUBLIC, request.name());

        channelRepository.save(channel);

        return toDto(channel);
    }

    @Override
    public ChannelDto createPrivate(PrivateChannelCreateRequest request) {

        if (request.participantIds() == null || request.participantIds().isEmpty()){
            throw new IllegalArgumentException("participantIds는 비워둘 수 없습니다.");
        }


        for (UUID userId : request.participantIds()) {
            if (userRepository.findById(userId).isEmpty()) {
                throw new NoSuchElementException("User with id " + userId + " not found");
            }
        }

        Channel channel = new Channel(Channel.ChannelType.PRIVATE, null);

        channelRepository.save(channel);

        for (UUID userId : request.participantIds()) {

            ReadStatus readStatus = new ReadStatus(userId, channel.getId(), channel.getCreatedAt(), Instant.now());
            readStatusRepository.save(readStatus);
        }

        return toDto(channel);
    }

    @Override
    public ChannelDto find(UUID channelId) {
        return toDto(findChannel(channelId));

    }

    @Override
    public List<ChannelDto> findAllByUserId(UUID userId) {
        Set<UUID> channelSet = readStatusRepository.findAllByUserId(userId).stream()
                .map(ReadStatus::getChannelId)
                .collect(Collectors.toSet());

        return channelRepository.findAll().stream()
                .filter(c -> c.getChannelType() == Channel.ChannelType.PUBLIC ||
                        channelSet.contains(c.getId()))
                .map(this::toDto)
                .toList();

    }

    @Override
    public ChannelDto update(UUID channelId, PublicChannelUpdateRequest request) {
        Channel channel = findChannel(channelId);

        if (channel.getChannelType() == Channel.ChannelType.PRIVATE)
            throw new IllegalArgumentException("비공개 채널입니다.");


        channel.update(request.newName());

        channelRepository.save(channel);




        return toDto(channel);
    }

    @Override
    public void delete(UUID channelId) {
        messageRepository.findAll().stream()
                .filter(m -> m.getChannelId().equals(channelId))
                .forEach(m -> messageRepository.delete(m.getId()));

        readStatusRepository.findAllByChannelId(channelId)
                .forEach(r -> readStatusRepository.delete(r.getId()));

        channelRepository.delete(channelId);
    }
}
