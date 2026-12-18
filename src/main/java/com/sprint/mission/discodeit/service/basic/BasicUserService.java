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
    public UserDto create(UserCreateRequest request, Optional<BinaryContentCreateRequest> profile) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("이미 있는 username입니다: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("이미 있는 email입니다: " + request.email());
        }

        UUID profileId = null;
        if (profile.isPresent()) {
            BinaryContentCreateRequest p = profile.get();
            profileId = binaryContentRepository.save(
                    new BinaryContent(p.fileName(), p.contentType(), p.bytes())).getId();
        }

        User user = userRepository.save(
                new User(request.username(), request.email(), request.password(), profileId));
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
        User user = findUser(userId);

        String newUsername = request.newUsername();
        if (newUsername != null && !newUsername.equals(user.getUsername())
                && userRepository.existsByUsername(newUsername)) {
            throw new IllegalArgumentException("이미 있는 username입니다: " + newUsername);
        }
        String newEmail = request.newEmail();
        if (newEmail != null && !newEmail.equals(user.getEmail())
                && userRepository.existsByEmail(newEmail)) {
            throw new IllegalArgumentException("이미 있는 email입니다: " + newEmail);
        }

        UUID newProfileId = null;
        if (profile.isPresent()) {
            UUID oldProfileId = user.getProfileId();
            BinaryContentCreateRequest p = profile.get();
            newProfileId = binaryContentRepository.save(
                    new BinaryContent(p.fileName(), p.contentType(), p.bytes())).getId();
            if (oldProfileId != null) {
                binaryContentRepository.deleteById(oldProfileId);
            }
        }

        user.update(newUsername, newEmail, request.newPassword(), newProfileId);
        return toDto(userRepository.save(user));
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
                .orElseThrow(() -> new NoSuchElementException("User with id " + userId + " not found"));
    }

    private UserDto toDto(User user) {
        boolean online = userStatusRepository.findByUserId(user.getId())
                .map(UserStatus::isOnline)
                .orElse(false);
        return new UserDto(user.getId(), user.getCreatedAt(), user.getUpdatedAt(),
                user.getUsername(), user.getEmail(), user.getProfileId(), online);
    }
}