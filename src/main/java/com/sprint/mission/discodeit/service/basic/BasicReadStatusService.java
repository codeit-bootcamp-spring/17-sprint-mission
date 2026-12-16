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
    public ReadStatus create(ReadStatusCreateRequest request){
        if(!userRepository.existsById(request.userId())){
            throw new NoSuchElementException("사용자가 존재하지 않습니다." + request.userId());
        }
        if(!channelRepository.existsById(request.channelId())){
            throw new NoSuchElementException("채널이 존재하지 않습니다." + request.userId());
        }
        if(readStatusRepository.findAllByUserId(request.userId()).stream().anyMatch((readStatus) -> readStatus.getChannelId().equals(request.channelId()))){
            throw new IllegalArgumentException("이미 읽음 기록이 존재합니다.");
        }
        return readStatusRepository.save(new ReadStatus(request.userId(),request.channelId(),request.lastReadAt()));

    }
    @Override
    public ReadStatus find(UUID readStatusId){
        return readStatusRepository.findById(readStatusId).orElseThrow(() -> new NoSuchElementException("읽음 기록이 존재하지 않습니다."));
    }
    @Override
    public List<ReadStatus> findAllByUserId(UUID userId){
        return readStatusRepository.findAllByUserId(userId);
    }
    @Override
    public ReadStatus update(UUID readStatusId, ReadStatusUpdateRequest request){
        ReadStatus readStatus = find(readStatusId);
        readStatus.update(request.newLastAt());
        return readStatusRepository.save(readStatus);

    }
    @Override
    public void delete(UUID readStatusId){
        find(readStatusId);
        readStatusRepository.deleteById(readStatusId);
    }
}
