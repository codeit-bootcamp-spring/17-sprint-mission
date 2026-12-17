package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserStatusCreateRequest;
import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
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
        UUID userId = request.userId();

        if (userRepository.findById(userId) == null) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다.");
        }
        if (userStatusRepository.findByUserId(userId).isPresent()) {
            throw new IllegalArgumentException("이 사용자의 UserStatus가 이미 있습니다.");
        }
        if (request.lastActiveAt() == null) {
            throw new IllegalArgumentException("마지막 접속 시간이 필요합니다.");
        }

        return userStatusRepository.save(
                new UserStatus(userId, request.lastActiveAt(), Instant.now())
        );
    }

    @Override
    public UserStatus find(UUID id) {
        return userStatusRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("유효하지 않은 id"));
    }

    @Override
    public List<UserStatus> findAll() {
        return userStatusRepository.findAll();
    }

    @Override
    public UserStatus update(UUID id, UserStatusUpdateRequest request) {
        UserStatus entity = find(id);
        entity.update(request.newLastActiveAt());
        return userStatusRepository.save(entity);
    }

    @Override
    public UserStatus updateByUserId(UUID userId, UserStatusUpdateRequest request) {
        UserStatus entity = userStatusRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("유효하지 않은 userId"));

        entity.update(request.newLastActiveAt());
        return userStatusRepository.save(entity);
    }

    @Override
    public void delete(UUID id) {
        userStatusRepository.deleteById(id);
    }
}
