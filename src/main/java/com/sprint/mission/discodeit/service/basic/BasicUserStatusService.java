package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.request.UserStatusCreateRequest;
import com.sprint.mission.discodeit.dto.request.UserStatusUpdateRequest;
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
public class BasicUserStatusService implements UserStatusService {
    private final UserStatusRepository userStatusRepository;
    private final UserRepository userRepository;

    @Override
    public UserStatus create(UserStatusCreateRequest request) {
        UUID userId = request.userId();

        // User 존재 확인
        if (!userRepository.existsById(userId)) {
            throw new NoSuchElementException("User를 찾을 수 없습니다. id=" + userId);
        }
        // 이미 있는지 확인 (사람당 하나)
        if (userStatusRepository.findByUserId(userId).isPresent()) {
            throw new IllegalArgumentException("이미 존재하는 UserStatus입니다. userId=" + userId);
        }
        // 저장
        UserStatus userStatus = new UserStatus(userId, request.lastActiveAt());
        return userStatusRepository.save(userStatus);
    }

    @Override
    public UserStatus find(UUID userStatusId) {
        return userStatusRepository.findById(userStatusId)
                .orElseThrow(() -> new NoSuchElementException("UserStatus를 찾을 수 없습니다. id=" + userStatusId));
    }

    @Override
    public List<UserStatus> findAll() {
        return userStatusRepository.findAll();
    }

    @Override
    public UserStatus update(UUID userStatusId, UserStatusUpdateRequest request) {
        UserStatus userStatus = find(userStatusId);           // id로 찾기
        userStatus.update(request.newLastActiveAt());
        return userStatusRepository.save(userStatus);
    }

    @Override
    public UserStatus updateByUserId(UUID userId, UserStatusUpdateRequest request) {
        UserStatus userStatus = userStatusRepository.findByUserId(userId)   // userId로 찾기
                .orElseThrow(() -> new NoSuchElementException("UserStatus를 찾을 수 없습니다. userId=" + userId));
        userStatus.update(request.newLastActiveAt());
        return userStatusRepository.save(userStatus);
    }

    @Override
    public void delete(UUID userStatusId) {
        find(userStatusId);   // 없으면 예외
        userStatusRepository.deleteById(userStatusId);
    }
}
