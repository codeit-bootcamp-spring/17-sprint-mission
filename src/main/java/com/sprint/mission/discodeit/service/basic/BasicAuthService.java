package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.status.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BasicAuthService implements AuthService {
    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;

    @Override
    public UserDto login(LoginRequest request){
        User user = userRepository.findAll().stream()
                .filter(u -> request.username().equals(u.getUserName()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("존재하지 않는 사용자 입니다." + request.username()));

        UserStatus userStatus = userStatusRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NoSuchElementException("유저 상태를 찾을 수 없습니다."));

        userStatus.update(Instant.now());
        userStatusRepository.save(userStatus);

        if (!user.getPassword().equals(request.password()))
            throw new IllegalArgumentException("비밀번호가 일치하지 않습니다");

        return new UserDto(user.getId(), user.getCreatedAt(),user.getUpdatedAt(),
                user.getUserName(), user.getUserEmail(), user.getProfileId(), userStatus.isOnline());
    }
}
