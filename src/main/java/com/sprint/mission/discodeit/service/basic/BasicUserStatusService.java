package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserStatusCreateRequest;
import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.UserStatusService;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicUserStatusService implements UserStatusService {
    // --- Fields ---
    private final UserStatusRepository userStatusRepository;
    private final UserRepository userRepository;

    // --- UserStatusService Implementation ---
    @Override
    public UserStatus create(UserStatusCreateRequest request) {
        ValidationUtils.requireNonNull(request, "request");
        UUID userId = userRepository.findById(request.userId()).orElseThrow().getId();

        userStatusRepository.findByUserId(userId).ifPresent(s -> {
            throw new IllegalArgumentException("이 사용자의 UserStatus가 이미 있습니다.");
        });
        UserStatus userStatus = new UserStatus(userId, request.lastActiveAt());

        return userStatusRepository.save(userStatus);
    }

    @Override
    public UserStatus find(UUID id) {
        return userStatusRepository.findById(id).orElseThrow();
    }

    @Override
    public List<UserStatus> findAll() {
        return userStatusRepository.findAll();
    }

    @Override
    public UserStatus update(UUID id, UserStatusUpdateRequest request) {
        UserStatus userStatus = userStatusRepository.findById(id).orElseThrow();
        ValidationUtils.requireNonNull(request, "request");

        if (userStatus.update(request.newLastActiveAt()))
            userStatusRepository.save(userStatus);
        return userStatus;
    }

    @Override
    public UserStatus updateByUserId(UUID userId, UserStatusUpdateRequest request) {
        UserStatus userStatus = userStatusRepository.findByUserId(userId).orElseThrow();
        ValidationUtils.requireNonNull(request, "request");

        if (userStatus.update(request.newLastActiveAt()))
            userStatusRepository.save(userStatus);
        return userStatus;
    }

    @Override
    public void delete(UUID id) {
        userStatusRepository.deleteById(id);
    }
}
