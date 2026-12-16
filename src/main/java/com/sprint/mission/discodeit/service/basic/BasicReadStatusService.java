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
        UUID userId = request.userId();
        UUID channelId = request.channelId();

        if (userRepository.findById(userId) == null) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다.");
        }
        if (channelRepository.findById(channelId) == null) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다.");
        }

        boolean alreadyExists = readStatusRepository.findAllByUserId(userId).stream()
                .anyMatch(status -> channelId.equals(status.getChannelId()));

        if (alreadyExists) {
            throw new IllegalArgumentException("이 사용자의 ReadStatus가 이미 있습니다.");
        }

        return readStatusRepository.save(
                new ReadStatus(userId, channelId, request.lastReadAt(), Instant.now())
        );
    }

    @Override
    public ReadStatus find(UUID id) {
        return readStatusRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("유효하지 않은 id"));
    }

    @Override
    public List<ReadStatus> findAllByUserId(UUID userId) {
        return readStatusRepository.findAllByUserId(userId);
    }

    @Override
    public ReadStatus update(UUID id, ReadStatusUpdateRequest request) {
        ReadStatus status = find(id);
        status.update(request.lastReadAt());
        return readStatusRepository.save(status);
    }

    @Override
    public void delete(UUID id) {
        readStatusRepository.deleteById(id);
    }
}
