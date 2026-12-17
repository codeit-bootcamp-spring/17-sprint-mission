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

@RequiredArgsConstructor
@Service
public class BasicUserService implements UserService {
    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;
    private final BinaryContentRepository binaryContentRepository;

    @Override
    public UserDto create(UserCreateRequest request, Optional<BinaryContentCreateRequest> profile) {
        if (userRepository.existsByUsername(request.username()))
            throw new IllegalArgumentException("이미 있는 username입니다: " + request.username());
        if (userRepository.existsByEmail(request.email()))
            throw new IllegalArgumentException("이미 있는 email입니다: " + request.email());

        UUID profileId = null;
        if (profile.isPresent()) {
            BinaryContentCreateRequest profileRequest = profile.get();
            profileId = binaryContentRepository.save(new BinaryContent(profileRequest.fileName(), profileRequest.contentType(), profileRequest.bytes(), Instant.now())).getId();
        }

        User user = userRepository.save(new User(request.username(), request.email(), request.password(), profileId, Instant.now()));
        userStatusRepository.save(new UserStatus(user.getId(), Instant.now(), Instant.now()));

        return toDto(user);
    }

    @Override
    public UserDto find(UUID id) {
        User entity = userRepository.findById(id);
        if (entity == null)
            throw new NoSuchElementException("유효하지 않은 id");

        return toDto(entity);
    }

    @Override
    public List<UserDto> findAll() {
        return userRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public UserDto update(UUID id, UserUpdateRequest request, Optional<BinaryContentCreateRequest> profile) {
        User entity = userRepository.findById(id);
        if (entity == null)
            throw new NoSuchElementException("유효하지 않은 id");

        if (!entity.getName().equals(request.newUsername()) && userRepository.existsByUsername(request.newUsername()))
            throw new IllegalArgumentException("이미 있는 username입니다: " + request.newUsername());
        if (!entity.getEmail().equals(request.newEmail()) && userRepository.existsByEmail(request.newEmail()))
            throw new IllegalArgumentException("이미 있는 email입니다: " + request.newEmail());

        UUID oldProfileId = entity.getProfileId();
        UUID newProfileId = oldProfileId;
        if (profile.isPresent()) {
            BinaryContentCreateRequest profileRequest = profile.get();
            newProfileId = binaryContentRepository.save(new BinaryContent(profileRequest.fileName(), profileRequest.contentType(), profileRequest.bytes(), Instant.now())).getId();
        }

        User savedUser = userRepository.save(entity.update(request.newUsername(), request.newEmail(), request.newPassword(), newProfileId, Instant.now()));

        if(profile.isPresent() && oldProfileId != null) {
            binaryContentRepository.deleteById(oldProfileId);
        }

        return toDto(savedUser);
    }

    @Override
    public void delete(UUID id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new NoSuchElementException("유효하지 않은 id");
        }

        UUID profileId = user.getProfileId();
        if (profileId != null) {
            binaryContentRepository.deleteById(profileId);
        }

        userStatusRepository.findByUserId(id)
                .ifPresent(status -> userStatusRepository.deleteById(status.getId()));

        userRepository.delete(id);
    }

    private UserDto toDto(User user) {
        boolean online = userStatusRepository.findByUserId(user.getId())
                .map(UserStatus::isOnline)
                .orElse(false);
        return new UserDto(
                user.getId(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getName(),
                user.getEmail(),
                user.getProfileId(),
                online
        );
    }
}
