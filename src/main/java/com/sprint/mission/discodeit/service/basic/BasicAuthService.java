package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.exception.BusinessException;
import com.sprint.mission.discodeit.exception.BusinessErrorCode;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class BasicAuthService implements AuthService {
    // --- Fields ---
    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;

    // --- AuthService Implementation ---
    @Override
    public UserDto login(LoginRequest request) {
        ValidationUtils.requireNonNull(request, "request");

        User user = userRepository.findByUsername(request.username()).orElse(null);
        if(user == null || !user.getPassword().equals(request.password())){
            throw new BusinessException(BusinessErrorCode.INVALID_CREDENTIALS);
        }

        return toDto(user);
    }

    // --- Private Methods ---
    private UserDto toDto(User user) {
        boolean online = userStatusRepository.findByUserId(user.getId())
                .map(UserStatus::isOnline)
                .orElse(false);

        return new UserDto(user.getId(), user.getCreatedAt(), user.getUpdatedAt(), user.getUsername(),
                user.getEmail(), user.getProfileId(), online);
    }
}
