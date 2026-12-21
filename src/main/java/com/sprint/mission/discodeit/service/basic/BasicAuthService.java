package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BasicAuthService implements AuthService {

    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;
    private final UserService userService;

    @Override
    public UserDto login(LoginRequest request) {

        Optional<User> user = userRepository.findByUserName(request.username());
        if (user.isEmpty()){
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다.");
        }
        // 비밀번호가 일치한다면 사용자 정보 반환
        if (user.get().getPassword().equals(request.password())){
            return toDto(user.get());
        }
        else{
            // 보안을 위해 비밀번호 불일치를 알리지 않음
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다.");
        }
    }

    private UserDto toDto(User user){
        boolean isOnline = userStatusRepository.findByUserId(user.getId())
                .map(UserStatus::isOnline)
                .orElse(false);
        return new UserDto(user.getId(), user.getCreatedAt(), user.getUpdatedAt(),
                user.getUsername(), user.getEmail(), user.getProfileId(), isOnline);
    }
}
