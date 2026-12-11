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
        //사용자와 채널이 있는지
        if (!userRepository.existsById(request.userId())) {
            throw new NoSuchElementException("사용자를 찾을 수 없습니다. id= " + request.userId());
        }
        if (!channelRepository.existsById(request.channelId())) {
            throw new NoSuchElementException("채널을 찾을 수 없습니다. id= " + request.channelId());
        }
        // 같은 사용자와 채널의 ReadStatus가 이미 있으면 예외.
        boolean exists = readStatusRepository.findAllByUserId(request.userId()).stream()
                .anyMatch(r -> r.getChannelId().equals(request.channelId()));
        if (exists) {//null 일때
            throw new IllegalArgumentException("이미 ReadStatus가 있습니다. userId= " + request.userId()
                    + ", channelId= " + request.channelId());
        }
        return readStatusRepository.save(new ReadStatus(
                request.userId(), request.channelId(), request.lastReadAt()));
    }
    @Override
    public ReadStatus find(UUID readStatusId){
        return findReadStatus(readStatusId);
    }
    @Override
    public List<ReadStatus> findAllByUserId(UUID userId){
        return readStatusRepository.findAllByUserId(userId);
    }
    @Override
    public ReadStatus update(UUID readStatusId, ReadStatusUpdateRequest request) {
        ReadStatus readStatus = findReadStatus(readStatusId);
        readStatus.update(request.newLastReadAt());

        return readStatusRepository.save(readStatus);
    }
    @Override
    public void delete(UUID readStatusId){
        findReadStatus(readStatusId);
        readStatusRepository.deleteById(readStatusId);
    }

    private ReadStatus findReadStatus(UUID readStatusId) {
        return readStatusRepository.findById(readStatusId)
                .orElseThrow(() -> new NoSuchElementException("ReadStatus를 찾을 수 없습니다. id="+ readStatusId));
    }
}
