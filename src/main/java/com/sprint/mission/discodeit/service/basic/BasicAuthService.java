package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.AuthService;
import com.sprint.mission.discodeit.service.UserService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BasicAuthService implements AuthService {
    private final UserRepository userRepository;
    private final UserService userService;

    @Override
    public UserDto login(LoginRequest request) {
        //1. 사용자 조회
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(()-> new IllegalArgumentException(
                        "아이디 또는 비밀번호가 일치하지 않았습니다."
                        ));
        //2.비밀번호 검증
        if (!user.getPassword().equals(request.password())) {
            throw new IllegalArgumentException("아이디 또는 비밀번호가 일치하지 않습니다.");
        }
        //3. 비밀번호를 제외한 UserDto 변환
        return userService.find(user.getId());
    }
}
