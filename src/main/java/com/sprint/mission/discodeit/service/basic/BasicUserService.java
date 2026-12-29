package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicUserService implements UserService {

  private final UserRepository userRepository;
  private final UserStatusRepository userStatusRepository;
  private final BinaryContentRepository binaryContentRepository;

  @Override
  public UserDto create(
      UserCreateRequest userCreateRequest, Optional<BinaryContentCreateRequest> profile) {

    String username = userCreateRequest.username();
    String email = userCreateRequest.email();

    if (username == null
        || username.isBlank()
        || email == null
        || email.isBlank()
        || userCreateRequest.password() == null
        || userCreateRequest.password().isBlank()) {
      throw new IllegalArgumentException("username, email, password는 비워 둘 수 없습니다.");
    }

    // 저장 전 이름과 이메일 중복 확인
    if (userRepository.existsByUsername(userCreateRequest.username())) {
      throw new IllegalArgumentException("이미 있는 username입니다: " + userCreateRequest.username());
    }
    if (userRepository.existsByEmail(userCreateRequest.email())) {
      throw new IllegalArgumentException("이미 있는 email입니다: " + userCreateRequest.email());
    }
    // 프로필 이미지가 있다면 BinaryContent 로 저장 후 id 를 받음
    UUID profileId = null;
    if (profile.isPresent()) {
      BinaryContentCreateRequest p = profile.get();
      profileId =
          binaryContentRepository
              .save(new BinaryContent(p.fileName(), p.contentType(), p.bytes()))
              .getId();
    }
    User user =
        userRepository.save(
            new User(
                userCreateRequest.username(),
                userCreateRequest.email(),
                userCreateRequest.password(),
                profileId)); // 첫 생성이므로 프로필 없을 수 있음
    userStatusRepository.save(new UserStatus(user.getId(), Instant.now()));
    return toDto(user);
  }

  @Override
  public UserDto find(UUID userId) {
    return toDto(findUser(userId));
  }

  @Override
  public List<UserDto> findAll() {
    return userRepository.findAll().stream().map(this::toDto).toList();
  }

  @Override
  public UserDto update(
      UUID userId,
      UserUpdateRequest userUpdateRequest,
      Optional<BinaryContentCreateRequest> profile) {

    User user = findUser(userId);

    Optional<User> sameNameUser = userRepository.findByUsername(userUpdateRequest.newUsername());
    Optional<User> sameEmailUser = userRepository.findByEmail(userUpdateRequest.newEmail());

    // 같은 이름이 존재하고 && 타인이라면 -> 변경자의 이름과 변경하려는 이름이 다르다면
    if (sameNameUser.isPresent() && !user.getUsername().equals(userUpdateRequest.newUsername())) {
      throw new IllegalArgumentException("이미 있는 username입니다: " + userUpdateRequest.newUsername());
    }
    // 같은 이메일이 존재하고 && 타인이라면 -> 변경자의 이메일과 변경하려는 이메일이 다르다면
    if (sameEmailUser.isPresent() && !user.getEmail().equals(userUpdateRequest.newEmail())) {
      throw new IllegalArgumentException("이미 있는 email입니다: " + userUpdateRequest.newEmail());
    }

    // 기존 프로필 저장
    UUID profileId = user.getProfileId();

    // 수정하려는 프로필이 있다면 repository 에 저장
    if (profile.isPresent()) {
      BinaryContentCreateRequest p = profile.get();
      profileId =
          binaryContentRepository
              .save(new BinaryContent(p.fileName(), p.contentType(), p.bytes()))
              .getId();

      // 새 프로필이 저장되었다면 이전 프로필 삭제
      if (user.getProfileId() != null) {
        binaryContentRepository.deleteById(user.getProfileId());
      }
    }

    // 수정 시 변경되지 않은 값에 null 이 들어가지 않도록 방지
    String newName = userUpdateRequest.newUsername();
    String newEmail = userUpdateRequest.newEmail();

    if (newName == null || newName.isBlank()) {
      newName = user.getUsername();
    }
    if (newEmail == null || newEmail.isBlank()) {
      newEmail = user.getEmail();
    }

    user.update(newName, newEmail, profileId);
    userRepository.save(user);

    Optional<UserStatus> userStatus = userStatusRepository.findByUserId(userId);
    if (userStatus.isPresent()) {
      userStatus.get().update(Instant.now());
      userStatusRepository.save(userStatus.get());
    } else {
      userStatusRepository.save(new UserStatus(userId, Instant.now()));
    }
    return toDto(user);
  }

  @Override
  public void delete(UUID userId) {
    User user =
        userRepository
            .findById(userId)
            .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다. id=" + userId));

    // 유저가 존재한다면 유저의 프로필 id 찾음
    Optional<BinaryContent> profile = binaryContentRepository.findById(user.getProfileId());
    if (profile.isPresent()) {
      binaryContentRepository.deleteById(profile.get().getId());
    }
    userStatusRepository.deleteByUserId(userId);
    userRepository.deleteById(userId);
  }

  private User findUser(UUID userId) {
    return userRepository
        .findById(userId)
        .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다. id=" + userId));
  }

  @Override
  public UserDto toDto(User user) {
    boolean isOnline =
        userStatusRepository.findByUserId(user.getId()).map(UserStatus::isOnline).orElse(false);
    return new UserDto(
        user.getId(),
        user.getCreatedAt(),
        user.getUpdatedAt(),
        user.getUsername(),
        user.getEmail(),
        user.getProfileId(),
        isOnline);
  }
}
