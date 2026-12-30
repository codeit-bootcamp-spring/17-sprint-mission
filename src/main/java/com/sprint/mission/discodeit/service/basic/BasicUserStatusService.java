package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserStatusCreateRequest;
import com.sprint.mission.discodeit.dto.UserStatusDto;
import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.exception.BusinessException;
import com.sprint.mission.discodeit.exception.BusinessErrorCode;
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
    public UserStatusDto create(UserStatusCreateRequest request) {
        ValidationUtils.requireNonNull(request, "request");
        UUID userId = userRepository.findById(request.userId())
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_NOT_FOUND))
                .getId();

        userStatusRepository.findByUserId(userId).ifPresent(s -> {
            throw new BusinessException(BusinessErrorCode.DUPLICATE_USER_STATUS);
        });
        UserStatus userStatus = new UserStatus(userId, request.lastActiveAt());
        userStatusRepository.save(userStatus);
        return toDto(userStatus);
    }

    @Override
    public UserStatusDto find(UUID id) {
        UserStatus userStatus = userStatusRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_STATUS_NOT_FOUND));

        return toDto(userStatus);
    }

    @Override
    public List<UserStatusDto> findAll() {
        return userStatusRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public UserStatusDto update(UUID id, UserStatusUpdateRequest request) {
        UserStatus userStatus = userStatusRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_STATUS_NOT_FOUND));
        ValidationUtils.requireNonNull(request, "request");

        if (userStatus.update(request.newLastActiveAt()))
            userStatusRepository.save(userStatus);
        return toDto(userStatus);
    }

    @Override
    public UserStatusDto updateByUserId(UUID userId, UserStatusUpdateRequest request) {
        UserStatus userStatus = userStatusRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_STATUS_NOT_FOUND));
        ValidationUtils.requireNonNull(request, "request");

        if (userStatus.update(request.newLastActiveAt()))
            userStatusRepository.save(userStatus);
        return toDto(userStatus);
    }

    @Override
    public void delete(UUID id) {
        userStatusRepository.deleteById(id);
    }

// --- Private Methods ---
    private UserStatusDto toDto(UserStatus userStatus) {
        return new UserStatusDto(
                userStatus.getId(),
                userStatus.getCreatedAt(),
                userStatus.getUpdatedAt(),
                userStatus.getUserId(),
                userStatus.getLastActiveAt());
    }
}
