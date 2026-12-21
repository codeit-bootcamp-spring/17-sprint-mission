package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserStatusCreateRequest;

import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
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
        userRepository.findById(request.userId())
                .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다. id=" + request.userId()));

        findAll().stream()
                .filter(status -> status.getUserId().equals(request.userId()))
                .findFirst()
                .ifPresent(status -> {throw new IllegalArgumentException("사용자 상태가 이미 존재합니다.");});

        UserStatus userStatus = new UserStatus(request.userId(), request.lastActiveAt());
        userStatusRepository.save(userStatus);
        return userStatus;
    }

    @Override
    public UserStatus find(UUID id) {
        return userStatusRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("사용자 상태가 없습니다. id=" + id));
    }

    @Override
    public List<UserStatus> findAll() {
        return userStatusRepository.findAll();
    }

    @Override
    public UserStatus update(UUID id, UserStatusUpdateRequest request) {

        UserStatus status = find(id);
        status.update(request.newLastActiveAt());
        return userStatusRepository.save(status);
    }

    @Override
    public UserStatus updateByUserId(UUID userId, UserStatusUpdateRequest request) {

        // 1. 유저 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다. id=" + userId));
        // 2. 유저의 UserState 조회
        UserStatus status = findAll().stream()
                .filter(stat -> stat.getUserId().equals(userId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("사용자 상태가 없습니다. UserId=" + userId));
        // 3. 접속 시간을 업데이트
        return update(status.getId(), request);
    }

    @Override
    public void delete(UUID id) {
        find(id);
        userStatusRepository.deleteById(id);
    }
}
