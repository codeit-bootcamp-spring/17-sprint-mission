package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.exception.BusinessException;
import com.sprint.mission.discodeit.exception.BusinessErrorCode;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.utils.DefaultValueUtils;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BasicUserService implements UserService {
// --- Fields ---
    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;
    private final BinaryContentRepository binaryContentRepository;

// --- UserService Implementation ---
    @Override
    public UserDto create(UserCreateRequest request, Optional<BinaryContentCreateRequest> profile) {
        ValidationUtils.requireNonNull(request, "request");

        if (userRepository.existsByUsername(request.username()))
            throw new BusinessException(BusinessErrorCode.DUPLICATE_USERNAME);
        if (userRepository.existsByEmail(request.email()))
            throw new BusinessException(BusinessErrorCode.DUPLICATE_EMAIL);

        BinaryContent binaryContent = null;
        UUID profileId = null;
        if (profile.isPresent()) {
            BinaryContentCreateRequest profileRequest = profile.get();
            binaryContent = new BinaryContent(profileRequest.fileName(), profileRequest.contentType(), profileRequest.bytes());
            profileId = binaryContent.getId();
        }
        User user = new User(request.username(), request.email(), request.password(), profileId);
        UserStatus userStatus = new UserStatus(user.getId(), user.getCreatedAt());

        if(binaryContent != null)
            binaryContentRepository.save(binaryContent);
        userRepository.save(user);
        userStatusRepository.save(userStatus);
        return toDto(user);
    }

    @Override
    public UserDto find(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_NOT_FOUND));

        return toDto(user);
    }

    @Override
    public List<UserDto> findAll() {
        return userRepository.findAll().stream().map(this::toDto).toList();
    }

    @Override
    public UserDto update(UUID id, UserUpdateRequest request, Optional<BinaryContentCreateRequest> profile) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_NOT_FOUND));
        ValidationUtils.requireNonNull(request, "request");

        String newUsername = DefaultValueUtils.defaultIfBlank(request.newUsername(), user.getUsername());
        String newEmail = DefaultValueUtils.defaultIfBlank(request.newEmail(), user.getEmail());
        String newPassword = DefaultValueUtils.defaultIfBlank(request.newPassword(), user.getPassword());

        if (!user.getUsername().equals(newUsername) && userRepository.existsByUsername(newUsername))
            throw new BusinessException(BusinessErrorCode.DUPLICATE_USERNAME);
        if (!user.getEmail().equals(newEmail) && userRepository.existsByEmail(newEmail))
            throw new BusinessException(BusinessErrorCode.DUPLICATE_EMAIL);

        BinaryContent newbinaryContent = null;
        UUID newProfileId = user.getProfileId();
        if (profile.isPresent()) {
            BinaryContentCreateRequest profileRequest = profile.get();
            newbinaryContent = new BinaryContent(profileRequest.fileName(), profileRequest.contentType(), profileRequest.bytes());
            newProfileId = newbinaryContent.getId();
        }

        if (user.update(newUsername, newEmail, newPassword, newProfileId)) {
            if(newbinaryContent != null)
                binaryContentRepository.save(newbinaryContent);

            userRepository.save(user);
        }

        return toDto(user);
    }

    @Override
    public void delete(UUID id) {
        userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.USER_NOT_FOUND));

        // 바이너리 컨텐츠 바로 삭제하지 않음.
        // 추후 한번에 정리
//        UUID profileId = user.getProfileId();
//        if (profileId != null) {
//            binaryContentRepository.deleteById(profileId);
//        }

        userStatusRepository.findByUserId(id).ifPresent(status -> userStatusRepository.deleteById(status.getId()));

        userRepository.deleteById(id);
    }

// --- Private Methods ---
    private UserDto toDto(User user) {
        boolean online = userStatusRepository.findByUserId(user.getId())
                .map(UserStatus::isOnline)
                .orElse(false);
        return new UserDto(
                user.getId(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getUsername(),
                user.getEmail(),
                user.getProfileId(),
                online
        );
    }
}
