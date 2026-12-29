package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusDto;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ReadStatusService;
import com.sprint.mission.discodeit.status.ReadStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicReadStatusService implements ReadStatusService {
    private final ReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;

    private void validateUserExists(UUID userId){
        userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다" + userId));
    }

    private void validateChannelExists(UUID channelId){
        channelRepository.findById(channelId)
                .orElseThrow(() -> new NoSuchElementException("채널을 찾을 수 없습니다" + channelId));
    }

    private void validateReadStatusNotExists(UUID userId, UUID channeId){
        boolean isExists = readStatusRepository.findAllByUserId(userId).stream()
                .anyMatch(r -> r.getChannelId().equals(channeId));

        if (isExists)
            throw new IllegalArgumentException("이미 존재하는 ReadStatus 입니다. userId : "
                    + userId + ", channelId : " + channeId);
    }

    private ReadStatusDto toDto(ReadStatus readStatus){
        return new ReadStatusDto(readStatus.getId(), readStatus.getCreatedAt(), readStatus.getUpdatedAt(),
                readStatus.getUserId(), readStatus.getChannelId());
    }

    private ReadStatus findReadStatus(UUID id){
        return readStatusRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("ReadStatus를 찾을 수 없습니다." + id));
    }

    @Override
    public ReadStatusDto create(ReadStatusCreateRequest request){
        validateUserExists(request.userId());
        validateChannelExists(request.channelId());
        validateReadStatusNotExists(request.userId(), request.channelId());

        ReadStatus readStatus = new ReadStatus(request.userId(), request.channelId(), Instant.now(), Instant.now());

        readStatusRepository.save(readStatus);

        return toDto(readStatus);
    }

    @Override
    public ReadStatusDto find(UUID id){
        return toDto(findReadStatus(id));
    }

    @Override
    public List<ReadStatusDto> findAllByUserId(UUID userId){
        return readStatusRepository.findAllByUserId(userId).stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public ReadStatusDto update(UUID id, ReadStatusUpdateRequest request){

        ReadStatus readStatus = findReadStatus(id);

        readStatus.update(request.newLastReadAt());

        readStatusRepository.save(readStatus);

        return toDto(readStatus);
    }

    @Override
    public void delete(UUID id){
        ReadStatus readStatus = findReadStatus(id);

        readStatusRepository.delete(readStatus.getId());
    }
}
