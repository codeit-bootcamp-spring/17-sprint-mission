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
    // 다른 Service 대신 필요한 Repository를 받습니다.
    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;
    private final BinaryContentRepository binaryContentRepository;

    @Override
    public UserDto create(UserCreateRequest request, Optional<BinaryContentCreateRequest> profile) {
        // 1. 중복 확인을 저장보다 먼저 합니다.
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("이미 있는 username입니다: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("이미 있는 email입니다: " + request.email());
        }
        // 2. 프로필 이미지가 있으면 BinaryContent로 저장하고 id를 받습니다.
        UUID profileId = null;
        if (profile.isPresent()) {
            BinaryContentCreateRequest p = profile.get();
            profileId = binaryContentRepository.save(new BinaryContent(p.fileName(), p.contentType(), p.bytes())).getId();
        }
        // 3. User 저장
        User user = userRepository.save(new User(request.username(), request.email(), request.password(), profileId));
        // 4. 방금 가입했으니 마지막 접속 시간은 지금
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
    public UserDto update(UUID userId, UserUpdateRequest request, Optional<BinaryContentCreateRequest> profile) {
        // 1. 사용자를 찾습니다.
        User user = findUser(userId);

        // 2. 바꿀 username, email이 다른 사용자와 겹치는지 확인 (요청 값이 지금 값과 같으면 건너뜀)
        if (request.username() != null && !request.username().equals(user.getUsername())) {
            if (userRepository.existsByUsername(request.username())) {
                throw new IllegalArgumentException("이미 있는 username입니다: " + request.username());
            }
        }
        if (request.email() != null && !request.email().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.email())) {
                throw new IllegalArgumentException("이미 있는 email입니다: " + request.email());
            }
        }

        // 3. 새 프로필 이미지가 있으면 새 BinaryContent를 저장하고 예전 프로필은 지웁니다.
        UUID profileId = user.getProfileId();
        if (profile.isPresent()) {
            BinaryContentCreateRequest p = profile.get();
            UUID savedProfileId = binaryContentRepository
                    .save(new BinaryContent(p.fileName(), p.contentType(), p.bytes()))
                    .getId();

            if (profileId != null) {
                binaryContentRepository.deleteById(profileId);
            }
            profileId = savedProfileId;
        }

        // 4. User의 값을 바꾸고 다시 저장합니다.
        user.update(request.username(), request.email(), request.password(), profileId);
        User updatedUser = userRepository.save(user);

        return toDto(updatedUser);
    }

    @Override
    public void delete(UUID userId) {

        User user = findUser(userId);

        if (user.getProfileId() != null) {
            binaryContentRepository.deleteById(user.getProfileId());
        }

        userStatusRepository.deleteByUserId(userId);

        userRepository.deleteById(userId);
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다. id=" + userId));
    }

    // User를 응답 DTO로 바꿉니다. find와 findAll이 같이 써서 결과가 어긋나지 않습니다.
    private UserDto toDto(User user) {
        boolean online = userStatusRepository.findByUserId(user.getId())
                .map(UserStatus::isOnline)
                .orElse(false);
        return new UserDto(user.getId(), user.getCreatedAt(), user.getUpdatedAt(),
                user.getUsername(), user.getEmail(), user.getProfileId(), online);
    }
}