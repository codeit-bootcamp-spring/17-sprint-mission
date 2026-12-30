package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.exception.BusinessException;
import com.sprint.mission.discodeit.exception.BusinessErrorCode;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.utils.DefaultValueUtils;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class BasicChannelService implements ChannelService {
    // --- Fields ---
    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final ReadStatusRepository readStatusRepository;
    private final MessageRepository messageRepository;

    // --- ChannelService Implementation ---
    @Override
    public ChannelDto createPublic(PublicChannelCreateRequest request) {
        ValidationUtils.requireNonNull(request, "request");

        Channel channel = Channel.createPublic(request.name(), request.description());
        channelRepository.save(channel);

        return toDto(channel, List.of(), null);
    }

    @Override
    public ChannelDto createPrivate(PrivateChannelCreateRequest request) {
        ValidationUtils.requireNonNull(request, "request");

        List<UUID> participantIds = ValidationUtils.requireNonEmpty(request.participantIds(), "participantIds")
                .stream().distinct().toList();

        // userId 검증
        participantIds.forEach(userId -> userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_NOT_FOUND)));

        Channel channel = Channel.createPrivate();
        List<ReadStatus> readStatuses = participantIds.stream()
                .map(userId -> new ReadStatus(userId, channel.getId(), null))
                .toList();

        readStatuses.forEach(readStatusRepository::save);
        channelRepository.save(channel);

        return toDto(channel, participantIds, null);
    }

    @Override
    public ChannelDto find(UUID id) {
        Channel channel = channelRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.CHANNEL_NOT_FOUND));

        return toDto(channel);
    }

    @Override
    public List<ChannelDto> findAllByUserId(UUID userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_NOT_FOUND));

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
        Channel channel = channelRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.CHANNEL_NOT_FOUND));
        ValidationUtils.requireNonNull(request, "request");

        String newName = DefaultValueUtils.defaultIfBlank(request.newName(), channel.getName());
        String newDescription = DefaultValueUtils.defaultIfEmpty(request.newDescription(), channel.getDescription());

        if (channel.update(newName, newDescription))
            channelRepository.save(channel);

        return toDto(channel);
    }

    @Override
    public void delete(UUID id) {
        channelRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.CHANNEL_NOT_FOUND));

        messageRepository.findAllByChannelId(id)
                .forEach(message -> messageRepository.deleteById(message.getId()));

        readStatusRepository.findAllByChannelId(id)
                .forEach(status -> readStatusRepository.deleteById(status.getId()));

        channelRepository.deleteById(id);
    }

    // --- Private Methods ---
    private ChannelDto toDto(Channel channel, List<UUID> participantIds, @Nullable Instant lastMessageAt) {
        return new ChannelDto(channel.getId(), channel.getType(), channel.getName(),
                channel.getDescription(), participantIds, lastMessageAt);
    }

    private ChannelDto toDto(Channel channel) {
        UUID channelId = channel.getId();

        List<UUID> participantIds = switch (channel.getType()) {
            case PUBLIC -> List.of();
            case PRIVATE -> readStatusRepository.findAllByChannelId(channelId).stream()
                    .map(ReadStatus::getUserId)
                    .toList();
        };

        Instant lastMessageAt = messageRepository.findAllByChannelId(channelId).stream()
                .map(Message::getCreatedAt)
                .max(Comparator.naturalOrder())
                .orElse(null);

        return toDto(channel, participantIds, lastMessageAt);
    }
}
