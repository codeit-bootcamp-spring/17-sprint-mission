package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.ReadStatus;

import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;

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
        //1. 사용자 존재 확인
        if(!userRepository.existsById(request.userId())) {
            throw new NoSuchElementException(
                    "사용자를 찾을 수 없습니다. id=" + request.userId()
            );
        }
        //2. 채널 존재 확인
        if(!channelRepository.existsById(request.channelId())) {
            throw new NoSuchElementException(
                    "채널을 찾을 수 없습니다. id=" + request.channelId()
            );
        }
        //3. 같은 사용자와 채널의 ReadStatus 중복 확인
        boolean exists = readStatusRepository.findAllByUserId(request.userId())
                .stream()
                .anyMatch(readStatus ->
                        readStatus.getChannelId().equals(request.channelId())
                );
        if(exists) {
            throw new IllegalArgumentException(
                    "이미 ReadStatus가 존재합니다. userId="
                    + request.userId()
                    + ", channelId=" + request.channelId()
            );
        }
        //4. ReadStatus 생성 및 저장
        ReadStatus readStatus = new ReadStatus(
                request.userId(),
                request.channelId(),
                request.lastReadAt()
        );
        return readStatusRepository.save(readStatus);
    }

    @Override
    public ReadStatus find(UUID readStatusId) {
        return readStatusRepository.findById(readStatusId)
                .orElseThrow(()-> new NoSuchElementException(
                        "ReadStatus를 찾을 수 없습니다. id=" + readStatusId
                ));
    }

    @Override
    public List<ReadStatus> findAllByUserId(UUID userId) {
        return readStatusRepository.findAllByUserId(userId);
    }

    @Override
    public ReadStatus update(UUID readStatusId, ReadStatusUpdateRequest request) {
        //1. ReadStatus 조회
        ReadStatus readStatus = find(readStatusId);
        //2. 마지막 읽음 시각 수정
        readStatus.update(request.lastReadAt());
        //3 변경 내용 저장
        return readStatusRepository.save(readStatus);
    }

    @Override
    public void delete(UUID readStatusId) {
        //1. ReadStatus 존재 확인
        ReadStatus readStatus = find(readStatusId);
        //2. ReadStatus 삭제
        readStatusRepository.deleteById(readStatus.getId());
    }
}
