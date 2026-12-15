package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.service.UserStatusService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;


@RequiredArgsConstructor
@Service
public class BasicAuthService implements AuthService {
    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;

    @Override
    public UserDto login(LoginRequest req) {
        User user = userRepository.findByName(req.username())
                .orElseThrow(() -> new IllegalArgumentException("일치하는 아이디가 없습니다."));
        if(!user.getPassword().equals(req.password())) throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        UserStatus status = userStatusRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NoSuchElementException("유저 상태를 찾을 수 없습니다."));
        status.updateLastUpdateAt();
        userStatusRepository.save(status);
        return UserDto.of(user,status);
    }
}
