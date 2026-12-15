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

@RequiredArgsConstructor
@Service
public class BasicReadStatusService implements ReadStatusService {
    private final ReadStatusRepository readStatusRepository;
    private final UserRepository userRepository;
    private final ChannelRepository channelRepository;

    @Override
    public ReadStatus create(ReadStatusCreateRequest req) {
        if(!userRepository.existsId(req.userId())) throw new NoSuchElementException("유저를 찾을 수 없습니다: " +req.userId());
        if(!channelRepository.existsId(req.channelId())) throw new NoSuchElementException("채널을 찾을 수 없습니다: " +req.channelId());
        List<ReadStatus> statuses = readStatusRepository.findAllByChannelId(req.channelId());
        if(statuses.stream().anyMatch(x -> x.getUserId().equals(req.userId()))) throw new IllegalStateException("이미 동일한 Status가 존재합니다.");

        return readStatusRepository.save(new ReadStatus(req.userId(), req.channelId(), Instant.now()));
    }

    @Override
    public ReadStatus find(UUID id) {
        return readStatusRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Status를 찾을 수 없습니다: " + id));
    }

    @Override
    public ReadStatus findByUserIdAndChannelId(UUID userId, UUID channelId) {
        return readStatusRepository.findByUserIdAndChannelId(userId,channelId).orElseThrow(() -> new NoSuchElementException("Status를 찾을 수 없습니다."));
    }

    @Override
    public List<ReadStatus> findAllByUserId(UUID userId) {
        return readStatusRepository.findAllByUserId(userId);
    }

    @Override
    public void update(ReadStatusUpdateRequest req) {
        ReadStatus status = findByUserIdAndChannelId(req.userId(), req.channelId());
        status.updateLastReadAt(Instant.now());
        readStatusRepository.save(status);
    }

    @Override
    public void delete(UUID id) {
        readStatusRepository.deleteById(id);
    }
}
