package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusDto;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ReadStatusService;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicReadStatusService implements ReadStatusService {
    // --- Fields ---
    private final ReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;

    // --- ReadStatusService Implementation ---
    @Override
    public ReadStatusDto create(ReadStatusCreateRequest request) {
        ValidationUtils.requireNonNull(request, "request");
        UUID userId = userRepository.findById(request.userId()).orElseThrow().getId();
        Channel channel = channelRepository.findById(request.channelId()).orElseThrow();

        if(channel.getType() == ChannelType.PRIVATE)
            throw new IllegalArgumentException("PRIVATE 타입 채널의 ReadStatus는 생성할 수 없습니다.");

        UUID channelId = channel.getId();
        boolean alreadyExists = readStatusRepository.findAllByUserId(userId).stream()
                .anyMatch(status -> channelId.equals(status.getChannelId()));
        if (alreadyExists) {
            throw new IllegalArgumentException("이 사용자의 ReadStatus가 이미 있습니다.");
        }

        ReadStatus readStatus = new ReadStatus(userId, channelId, request.lastReadAt());
        readStatusRepository.save(readStatus);
        return toDto(readStatus);
    }

    @Override
    public ReadStatusDto find(UUID id) {
        ReadStatus readStatus = readStatusRepository.findById(id).orElseThrow();

        return toDto(readStatus);
    }

    @Override
    public List<ReadStatusDto> findAllByUserId(UUID userId) {
        List<ReadStatus> readStatuses = readStatusRepository.findAllByUserId(userId);

        return readStatuses.stream().map(this::toDto).toList();
    }

    @Override
    public ReadStatusDto update(UUID id, ReadStatusUpdateRequest request) {
        ReadStatus readStatus = readStatusRepository.findById(id).orElseThrow();
        ValidationUtils.requireNonNull(request, "request");

        if(readStatus.update(request.newLastReadAt()))
            readStatusRepository.save(readStatus);

        return toDto(readStatus);
    }

    @Override
    public void delete(UUID id) {
        readStatusRepository.deleteById(id);
    }

    // --- Private Methods ---
    private ReadStatusDto toDto(ReadStatus readStatus) {

        return new ReadStatusDto(
                readStatus.getId(),
                readStatus.getCreatedAt(),
                readStatus.getUpdatedAt(),
                readStatus.getUserId(),
                readStatus.getChannelId(),
                readStatus.getLastReadAt()
        );
    }
}
