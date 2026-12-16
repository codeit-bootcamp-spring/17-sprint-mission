package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.ReadStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicReadStatusService implements ReadStatusService {

    private final ReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;

    @Override
    public ReadStatus create(ReadStatusCreateRequest request) {
        // 1. 사용자와 채널이 존재하는지 검증
        userRepository.findById(request.authorId())
                .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다. id=" + request.authorId()));
        channelRepository.findById(request.channelId())
                .orElseThrow(() -> new NoSuchElementException("채널을 찾을 수 없습니다. id=" + request.channelId()));

        // 2. 사용자의 UserStatus 가 이미 존재하는지 확인. 존재한다면 예외 발생
        findAllByUserId(request.authorId()).stream()
                .filter(status -> status.getChannelId().equals(request.channelId()))
                .findFirst()
                .ifPresent(status -> {throw new IllegalArgumentException("읽음 상태가 이미 존재합니다.");});
        ReadStatus readStatus = new ReadStatus(request.authorId(), request.channelId(), request.lastReadAt());

        return readStatusRepository.save(readStatus);
    }

    @Override
    public ReadStatus find(UUID id) {
        return readStatusRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("읽음 상태가 없습니다. id=" + id));
    }

    @Override
    public List<ReadStatus> findAllByUserId(UUID userId) {
        return readStatusRepository.findAll().stream()
                .filter(status -> status.getUserId().equals(userId))
                .toList();
    }

    @Override
    public ReadStatus update(UUID id, ReadStatusUpdateRequest request) {
        ReadStatus status = find(id);
        status.update(request.lastReadAt());
        readStatusRepository.save(status);
        return status;
    }

    @Override
    public void delete(UUID id) {
        find(id);
        readStatusRepository.deleteById(id);
    }

}
