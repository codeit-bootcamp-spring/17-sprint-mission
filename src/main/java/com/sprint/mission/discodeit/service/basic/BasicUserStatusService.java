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
public class BasicUserStatusService implements UserStatusService {
    private final UserStatusRepository userStatusRepository;
    private final UserRepository userRepository;

    @Override
    public UserStatus create(UserStatusCreateRequest request) {
        if (!userRepository.existsById(request.userId())) {
            throw new NoSuchElementException(
                    "사용자를 찾을 수 없습니다. id= " + request.userId());
        }
            if (userStatusRepository.findByUserId(request.userId())
                    .isPresent()) {
                throw new IllegalArgumentException(
                        "이미 UserStaus가 있습니다. userId= " + request.userId());
            }
            return userStatusRepository.save(
                    new UserStatus(request.userId(), request.lastActiveAt()));
        }

    @Override
    public UserStatus find(UUID userStatusId){
        return findUserStatus(userStatusId);
    }
    @Override
    public List<UserStatus> findAll() {
        return userStatusRepository.findAll();
    }
    @Override
    public UserStatus update(UUID userStatusId, UserStatusUpdateRequest request) {
        UserStatus userStatus = findUserStatus(userStatusId);
        userStatus.update(request.newLastActiveAt());
        return userStatusRepository.save(userStatus);
    }
    @Override
    public UserStatus updateByUserId(UUID userId, UserStatusUpdateRequest request) {
        UserStatus userStatus = userStatusRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException(
                        "UserStatus를 찾을 수 없습니다. userId= " + userId));
        userStatus.update(request.newLastActiveAt());
        return userStatusRepository.save(userStatus);
    }
    @Override
    public void delete(UUID userStatusId) {
        findUserStatus(userStatusId);
        userStatusRepository.deleteById(userStatusId);
    }

    private UserStatus findUserStatus(UUID userStatusId) {
        return userStatusRepository.findById(userStatusId)
                .orElseThrow(() -> new NoSuchElementException(
                        "UserStatus를 찾을수 없습니다. id= " + userStatusId));
    }
}
