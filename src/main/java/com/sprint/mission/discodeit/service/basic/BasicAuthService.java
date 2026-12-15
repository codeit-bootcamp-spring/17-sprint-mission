package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BasicAuthService implements AuthService {
    private final UserRepository userRepository;// 다른 서비스와 통신하지 않고 리포지토리만 불러옴

    @Override
    public User login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다. username= " + request.username()));
               if (!user.getPassword().equals(request.password())) {
                   throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
        }
               return user;
    }
}
