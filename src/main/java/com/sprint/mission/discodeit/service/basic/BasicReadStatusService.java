package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusDto;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.exception.BusinessException;
import com.sprint.mission.discodeit.exception.BusinessErrorCode;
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
        UUID userId = userRepository.findById(request.userId())
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_NOT_FOUND))
                .getId();
        Channel channel = channelRepository.findById(request.channelId())
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.CHANNEL_NOT_FOUND));

        if(channel.getType() == ChannelType.PRIVATE)
            throw new BusinessException(BusinessErrorCode.PRIVATE_CHANNEL_READ_STATUS_NOT_ALLOWED);

        UUID channelId = channel.getId();
        boolean alreadyExists = readStatusRepository.findAllByUserId(userId).stream()
                .anyMatch(status -> channelId.equals(status.getChannelId()));
        if (alreadyExists) {
            throw new BusinessException(BusinessErrorCode.DUPLICATE_READ_STATUS);
        }

        ReadStatus readStatus = new ReadStatus(userId, channelId, request.lastReadAt());
        readStatusRepository.save(readStatus);
        return toDto(readStatus);
    }

    @Override
    public ReadStatusDto find(UUID id) {
        ReadStatus readStatus = readStatusRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.READ_STATUS_NOT_FOUND));

        return toDto(readStatus);
    }

    @Override
    public List<ReadStatusDto> findAllByUserId(UUID userId) {
        List<ReadStatus> readStatuses = readStatusRepository.findAllByUserId(userId);

        return readStatuses.stream().map(this::toDto).toList();
    }

    @Override
    public ReadStatusDto update(UUID id, ReadStatusUpdateRequest request) {
        ReadStatus readStatus = readStatusRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.READ_STATUS_NOT_FOUND));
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
