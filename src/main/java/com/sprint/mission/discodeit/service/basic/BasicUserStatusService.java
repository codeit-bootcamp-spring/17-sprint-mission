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


@RequiredArgsConstructor
@Service
public class BasicUserStatusService implements UserStatusService {
    private final UserStatusRepository userStatusRepository;
    private final UserRepository userRepository;

    @Override
    public UserStatus create(UserStatusCreateRequest req) {
        if(!userRepository.existsId(req.userId())) throw new IllegalArgumentException("유저를 찾을 수 없습니다: " + req.userId());
        if(!userStatusRepository.findByUserId(req.userId()).isEmpty()) throw new IllegalArgumentException("이미 Status가 존재합니다: " + req.userId());

        return userStatusRepository.save(new UserStatus(req.userId()));
    }

    @Override
    public UserStatus find(UUID id) {
        return userStatusRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Status를 찾을 수 없습니다: " + id));
    }

    @Override
    public UserStatus findByUserId(UUID userId) {
        return userStatusRepository.findByUserId(userId).orElseThrow(() -> new NoSuchElementException("Status를 찾을 수 없습니다: " + userId));
    }

    @Override
    public List<UserStatus> findAll() {
        return userStatusRepository.findAll();
    }

    @Override
    public void update(UserStatusUpdateRequest req, UUID statusId) {
        UserStatus status = userStatusRepository.findById(statusId).orElseThrow(() -> new NoSuchElementException("Status를 찾을 수 없습니다: " + statusId));
        status.updateLastUpdateAt(req.newLastActiveAt());
        userStatusRepository.save(status);
    }

    @Override
    public void updateByUserId(UserStatusUpdateRequest req, UUID userId) {
        UserStatus status =
                userStatusRepository.findByUserId(userId).orElseThrow(() -> new NoSuchElementException("Status를 찾을 수 없습니다: " + userId));
        status.updateLastUpdateAt(req.newLastActiveAt());
        userStatusRepository.save(status);
    }

    @Override
    public void delete(UUID id) {
        userStatusRepository.deleteById(id);
    }
}
