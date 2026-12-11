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
            UserCreateRequest request, Optional<BinaryContentCreateRequest> profile) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("이미 사용중인 username 입니다: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("이미 사용중인 email 입니다: " + request.email());
        }
        // 프로필 이미지가 있으면 BinaryContent로 저장하고 id를 받습니다.
        UUID profileId =null;
        if (profile.isPresent()) {
            BinaryContentCreateRequest p = profile.get();
            profileId = binaryContentRepository.save(new BinaryContent(
                    p.fileName(), p.contentType(), p.bytes())).getId();
        }
        // 저장
        User user = userRepository.save(new User(
                request.username(), request.email(), request.password(), profileId));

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
            UUID userId, UserUpdateRequest request, Optional<BinaryContentCreateRequest> profile) {
        User user = findUser(userId); // 1.사용자를 먼저 찾는다
        //중복 확인
        if (!request.newUsername().equals(user.getUsername()) &&
                userRepository.existsByUsername(request.newUsername())) {
            throw new IllegalArgumentException("이미 사용중인 username 입니다: " + request.newUsername());
        }

        if (!request.newEmail().equals(user.getEmail()) &&
                userRepository.existsByEmail(request.newEmail())) {
            throw new IllegalArgumentException("이미 사용중인 email 입니다: " + request.newEmail());
        }

        // 새 프로필이 있으면 새 것을 먼저 저장하고, 예전거 삭제
        UUID newProfileId = user.getProfileId();
        if (profile.isPresent()) {
            BinaryContentCreateRequest p = profile.get();
            newProfileId = binaryContentRepository.save(
                    new BinaryContent(p.fileName(), p.contentType(), p.bytes())).getId();

            if (user.getProfileId() != null) {
                binaryContentRepository.deleteById(user.getProfileId()); // 예전 프로필 삭제
            }
        }
        // 값을 바꾸고 다시 저장 --> DTO 돌려주기
        user.update(
                request.newUsername(), request.newEmail(), request.newPassword(), newProfileId);
        userRepository.save(user);
        return toDto(user);
    }
    @Override
    public void delete(UUID userId) {
        User user = findUser(userId);
        // 프로필 이미지가 있으면 BinaryContent 삭제
        if (user.getProfileId() != null) {
            binaryContentRepository.deleteById(user.getProfileId());
        }
        // 사용자 UserStatus 삭제 --> 사용자 삭제
        userStatusRepository.deleteByUserId(userId);
        userRepository.deleteById(userId);
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다. id= " + userId));
    }
    // User를 응답 DTO로 바꿉니다. find findAll이 같이 써서 결과가 어긋나지 않습니다.
    private UserDto toDto(User user) {
        boolean online = userStatusRepository.findByUserId(user.getId())
                .map(UserStatus::isOnline)
                .orElse(false);
        return new UserDto(user.getId(), user.getCreatedAt(), user.getUpdatedAt(),
                user.getUsername(), user.getEmail(), user.getProfileId(), online);
    }
}
