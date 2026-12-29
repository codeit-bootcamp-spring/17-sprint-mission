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
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicUserStatusService implements UserStatusService {

  private final UserStatusRepository userStatusRepository;
  private final UserRepository userRepository;

  @Override
  public UserStatus create(UserStatusCreateRequest userStatusCreateRequest) {
    userRepository
        .findById(userStatusCreateRequest.userId())
        .orElseThrow(() ->
            new NoSuchElementException("사용자를 찾을 수 없습니다. id=" + userStatusCreateRequest.userId()));

    // 요청으로 들어온 userId 를 리파지토리에서 검색하고, 존재한다면 예외 발생
    if (userStatusRepository.findByUserId(userStatusCreateRequest.userId()).isPresent()) {
      throw new IllegalArgumentException("사용자 상태가 이미 존재합니다.");
    }

    UserStatus userStatus =
        new UserStatus(userStatusCreateRequest.userId(), userStatusCreateRequest.lastActiveAt());
    userStatusRepository.save(userStatus);
    return userStatus;
  }

  @Override
  public UserStatus find(UUID id) {
    return userStatusRepository
        .findById(id)
        .orElseThrow(() -> new NoSuchElementException("사용자 상태가 없습니다. id=" + id));
  }

  @Override
  public List<UserStatus> findAll() {
    return userStatusRepository.findAll();
  }

  @Override
  public UserStatus update(UUID id, UserStatusUpdateRequest userStatusUpdateRequest) {

    UserStatus status = find(id);
    status.update(userStatusUpdateRequest.newLastActiveAt());
    return userStatusRepository.save(status);
  }

  @Override
  public UserStatus updateByUserId(UUID userId, UserStatusUpdateRequest userStatusUpdateRequest) {
    // 1. 유저 조회
    if (!userRepository.existsById(userId)) {
      throw new NoSuchElementException("사용자를 찾을 수 없습니다. id=" + userId);
    }

    // 2. 유저의 UserState 조회
    UserStatus status =
        userStatusRepository
            .findByUserId(userId)
            .orElseThrow(() -> new NoSuchElementException("사용자 상태를 찾을 수 없습니다. id=" + userId));

    // 3. 접속 시간을 업데이트
    return update(status.getId(), userStatusUpdateRequest);
  }

  @Override
  public void delete(UUID id) {
    find(id);
    userStatusRepository.deleteById(id);
  }
}
