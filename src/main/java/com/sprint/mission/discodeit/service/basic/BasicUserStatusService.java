package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserStatusCreateRequest;
import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.UserStatusService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicUserStatusService implements  UserStatusService{
    private final UserStatusRepository userStatusRepository;
    private final UserRepository userRepository;

    @Override
    public UserStatus create(UserStatusCreateRequest request) {
        //1. 사용자 존재 확인
        if(!userRepository.existsById(request.userId())) {
            throw new NoSuchElementException(
                    "사용자를 찾을 수 없습니다. id=" + request.userId()
            );
        }
        //2. 이미 UserStatus가 있는지 확인
        if(userStatusRepository.findByUserId(request.userId()).isPresent()) {
            throw new IllegalArgumentException(
                    "이미 UserStatus가 존재합니다. userId=" + request.userId()
            );
        }
        //3. UserStatus 생성 및 저장
        UserStatus userStatus = new UserStatus(
                request.userId(),
                request.lastActiveAt()
        );
        return  userStatusRepository.save(userStatus);
    }

    @Override
    public UserStatus find(UUID userStatusId) {
        return userStatusRepository.findById(userStatusId)
                .orElseThrow(()->new NoSuchElementException(
                        "UserStatus를 찾을 수 없습니다. id=" + userStatusId
                ));
    }

    @Override
    public List<UserStatus> findAll() {
        return userStatusRepository.findAll();
    }

    @Override
    public UserStatus update(UUID userStatusId, UserStatusUpdateRequest request) {
        //1.UserStatus 조회
        UserStatus userStatus = find(userStatusId);
        //2. 마지막 접속 시간 수정
        userStatus.update(request.lastActiveAt());
        //3. 변경 내용 저장
        return userStatusRepository.save(userStatus);
    }
    @Override
    public UserStatus updateByUserId(UUID userId, UserStatusUpdateRequest request) {
        //1. 사용자 ID로 UserStatus 조회
        UserStatus userStatus = userStatusRepository.findByUserId(userId)
                .orElseThrow(()-> new NoSuchElementException(
                        "UserStatus를 찾을 수 없습니다. userId=" + userId
                ));
        //2. 마지막 접속 시간 수정
        userStatus.update(request.lastActiveAt());
        //3. 변경 내용 저장
        return userStatusRepository.save(userStatus);
    }

    @Override
    public void delete(UUID userStatusId) {
        //1. UserStatus 존재 확인
        UserStatus userStatus = find(userStatusId);
        //2. UserStatus 삭제
        userStatusRepository.deleteById(userStatus.getId());
    }
}
